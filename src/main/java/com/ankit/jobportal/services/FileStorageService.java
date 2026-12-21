
package com.ankit.jobportal.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path rootLocation;
    private final String jobSeekerDirectory;

    private static final long MAX_RESUME_SIZE = 5 * 1024 * 1024;
    private static final long MAX_PHOTO_SIZE = 5 * 1024 * 1024;

    public FileStorageService(
            @Value("${app.file-storage.location}") String storageLocation,
            @Value("${app.file-storage.job-seeker-directory:photos/candidate}")
            String jobSeekerDirectory) {

        this.rootLocation = Path.of(storageLocation)
                .toAbsolutePath()
                .normalize();

        this.jobSeekerDirectory = jobSeekerDirectory;
    }

    public String storeResume(MultipartFile file, Integer userId)
            throws IOException {

        validateFile(file, MAX_RESUME_SIZE);

        if (!hasPdfSignature(file)) {
            throw new IllegalArgumentException("Only valid PDF files are allowed");
        }

        String fileName = getSafeFileName(file);

        if (!fileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Resume must have a PDF extension");
        }

        return store(
                file,
                jobSeekerDirectory + "/" + userId,
                fileName
        );
    }

    // Store Job Seeker profile photo
    public String storeJobSeekerPhoto(MultipartFile file, Integer userId)
            throws IOException {

        validateFile(file, MAX_PHOTO_SIZE);

        String extension = getImageExtension(file);
        String fileName = getSafeFileName(file);

        if (!fileName.toLowerCase().endsWith(extension)) {
            throw new IllegalArgumentException(
                    "File extension does not match image content");
        }

        return store(
                file,
                jobSeekerDirectory + "/" + userId,
                fileName
        );
    }

    private String getSafeFileName(MultipartFile file) {

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || originalFileName.isBlank()) {
            throw new IllegalArgumentException("Invalid file name");
        }

        String fileName = org.springframework.util.StringUtils
                .cleanPath(originalFileName);

        if (!Path.of(fileName).getFileName().toString().equals(fileName)
                || fileName.equals(".")
                || fileName.equals("..")) {

            throw new IllegalArgumentException("Invalid file name");
        }

        return fileName;
    }

    // Validate file is present and within the allowed size
    private void validateFile(MultipartFile file, long maxSize) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Uploaded file is empty");
        }

        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB");
        }
    }

    // Save file using a generated unique filename
    private String store(
            MultipartFile file,
            String directory,
            String fileName) throws IOException {

        Path uploadDirectory = rootLocation
                .resolve(directory)
                .normalize();

        if (!uploadDirectory.startsWith(rootLocation)) {
            throw new SecurityException("Invalid storage path");
        }

        Files.createDirectories(uploadDirectory);

        Path destination = uploadDirectory
                .resolve(fileName)
                .normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new SecurityException("Invalid file path");
        }

        try (InputStream input = file.getInputStream()) {
            Files.copy(
                    input,
                    destination,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        }

        return fileName;
    }

    // Check PDF file signature
    private boolean hasPdfSignature(MultipartFile file)
            throws IOException {

        try (InputStream input = file.getInputStream()) {

            byte[] signature = input.readNBytes(5);

            return signature.length == 5
                    && signature[0] == '%'
                    && signature[1] == 'P'
                    && signature[2] == 'D'
                    && signature[3] == 'F'
                    && signature[4] == '-';
        }
    }

    // Check PNG file signature
    private boolean hasPngSignature(MultipartFile file)
            throws IOException {

        byte[] signature;

        try (InputStream input = file.getInputStream()) {
            signature = input.readNBytes(8);
        }

        byte[] pngSignature = {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A
        };

        return Arrays.equals(signature, pngSignature);
    }

    // Check JPEG file signature
    private boolean hasJpegSignature(MultipartFile file)
            throws IOException {

        try (InputStream input = file.getInputStream()) {

            int first = input.read();
            int second = input.read();
            int third = input.read();

            return first == 0xFF
                    && second == 0xD8
                    && third == 0xFF;
        }
    }

    // Identify image type from its actual content
    private String getImageExtension(MultipartFile file)
            throws IOException {

        String extension;

        if (hasPngSignature(file)) {
            extension = ".png";
        } else if (hasJpegSignature(file)) {
            extension = ".jpg";
        } else {
            throw new IllegalArgumentException(
                    "Only JPG, JPEG and PNG images are allowed");
        }

        // Confirm that Java can decode the image
        try (InputStream input = file.getInputStream()) {

            if (ImageIO.read(input) == null) {
                throw new IllegalArgumentException(
                        "Invalid image file");
            }
        }

        return extension;
    }


    public String storeRecruiterPhoto(MultipartFile file, Integer userId)
            throws IOException {

        validateFile(file, MAX_PHOTO_SIZE);

        String extension = getImageExtension(file);
        String fileName = getSafeFileName(file);

        String lowerName = fileName.toLowerCase();

        boolean validExtension = extension.equals(".jpg")
                ? lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")
                : lowerName.endsWith(".png");

        if (!validExtension) {
            throw new IllegalArgumentException(
                    "File extension does not match image content");
        }

        return store(
                file,
                "photos/recruiter/" + userId,
                fileName
        );
    }


    public void deleteJobSeekerFile(String fileName, Integer userId) throws IOException {

        if (fileName == null || fileName.isBlank()) {
            return;
        }

        // Only allow a filename, not a path.
        if (!Path.of(fileName).getFileName().toString().equals(fileName)) {
            throw new SecurityException("Invalid file name");
        }

        Path userDirectory = rootLocation
                .resolve(jobSeekerDirectory)
                .resolve(String.valueOf(userId))
                .normalize();

        Path filePath = userDirectory.resolve(fileName).normalize();

        if (!filePath.startsWith(userDirectory)) {
            throw new SecurityException("Invalid file path");
        }

        Files.deleteIfExists(filePath);
    }
}
