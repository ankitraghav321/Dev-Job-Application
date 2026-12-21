package com.ankit.jobportal.controller.api;

import com.ankit.jobportal.dto.user.*;
import com.ankit.jobportal.services.UsersService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UsersService usersService;

    public UserApiController(UsersService usersService) {
        this.usersService = usersService;
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser() {

        CurrentUserResponse response =
                usersService.getCurrentUserResponse();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me/job-seeker-profile")
    @PreAuthorize("hasAuthority('Job Seeker')")
    public ResponseEntity<JobSeekerProfileResponse> updateJobSeekerProfile(
            @RequestBody JobSeekerProfileUpdateRequest request) {

        JobSeekerProfileResponse response =
                usersService.updateJobSeekerProfile(request);

        return ResponseEntity.ok(response);
    }


    @PutMapping(
            value = "/me/job-seeker-profile",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('Job Seeker')")
    public ResponseEntity<JobSeekerProfileResponse> updateJobSeekerProfileWithFiles(

            @RequestPart("profile")
            JobSeekerProfileUpdateRequest request,

            @RequestPart(value = "resume", required = false)
            MultipartFile resume,

            @RequestPart(value = "profilePhoto", required = false)
            MultipartFile profilePhoto
    ) throws IOException {

        JobSeekerProfileResponse response =
                usersService.updateJobSeekerProfile(
                        request,
                        resume,
                        profilePhoto
                );

        return ResponseEntity.ok(response);
    }



    @PutMapping("/me/recruiter-profile")
    @PreAuthorize("hasAuthority('Recruiter')")
    public ResponseEntity<RecruiterProfileResponse> updateRecruiterProfile(
            @RequestBody RecruiterProfileUpdateRequest request) {

        RecruiterProfileResponse response =
                usersService.updateRecruiterProfile(request);

        return ResponseEntity.ok(response);
    }

    @PutMapping(
            value = "/me/recruiter-profile",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('Recruiter')")
    public ResponseEntity<RecruiterProfileResponse> updateRecruiterProfileWithPhoto(
            @RequestPart("profile") RecruiterProfileUpdateRequest request,
            @RequestPart(value = "profilePhoto", required = false)
            MultipartFile profilePhoto) throws IOException {

        RecruiterProfileResponse response =
                usersService.updateRecruiterProfile(request, profilePhoto);

        return ResponseEntity.ok(response);
    }

}