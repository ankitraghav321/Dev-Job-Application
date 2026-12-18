package com.ankit.jobportal.services;


import com.ankit.jobportal.dto.user.*;
import com.ankit.jobportal.entity.JobSeekerProfile;
import com.ankit.jobportal.entity.RecruiterProfile;
import com.ankit.jobportal.entity.Skills;
import com.ankit.jobportal.entity.Users;
import com.ankit.jobportal.repository.JobSeekerProfileRepository;
import com.ankit.jobportal.repository.RecruiterProfileRepository;
import com.ankit.jobportal.repository.UsersRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.Security;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UsersService {

    private final UsersRepository usersRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UsersService(UsersRepository usersRepository, JobSeekerProfileRepository jobSeekerProfileRepository, RecruiterProfileRepository recruiterProfileRepository, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional
    public Users addNew (Users users){
        users.setActive(true);
        users.setRegistrationDate(new Date(System.currentTimeMillis()));
        users.setPassword(passwordEncoder.encode(users.getPassword()));
        Users savedUser = usersRepository.save(users);


//        System.out.println("saved user ID : " +savedUser.getUserId()); // for test
//        System.out.println("Profile user ID: " +savedUser.getUserId()); //for test


        int userTypeId = users.getUserTypeId().getUserTypeId();
        System.out.println();
        if(userTypeId == 1){
            recruiterProfileRepository.save(new RecruiterProfile(savedUser));
        }else if (userTypeId == 2) {
            jobSeekerProfileRepository.save(
                    new JobSeekerProfile(savedUser)
            );
        } else {
            throw new IllegalArgumentException("Invalid user type");
        }

        return savedUser;
    }

    public Optional<Users> getUserByEmail(String email){
        return usersRepository.findByEmail(email);
    }

    public Object getCurrentUserProfile() {

        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        if(!(authentication instanceof AnonymousAuthenticationToken)){
            String username = authentication.getName();
            Users users = usersRepository.findByEmail(username).
                    orElseThrow(()->new UsernameNotFoundException("Could not found " + "user"));
            int userId =  users.getUserId();
            if(authentication.getAuthorities().contains(new SimpleGrantedAuthority("Recruiter"))){
                RecruiterProfile recruiterProfile = recruiterProfileRepository.findById(userId).orElse(new RecruiterProfile());
                return recruiterProfile;
            } else {
                JobSeekerProfile jobSeekerProfile = jobSeekerProfileRepository.findById(userId).orElse(new JobSeekerProfile());
                return jobSeekerProfile;
            }

        }
        return null;
    }

    public Users getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(!(authentication instanceof  AnonymousAuthenticationToken)){
            String username = authentication.getName();
            Users user = usersRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("Could not find the user"));

            return user;
        }
        return null;
    }

    public Users findByEmail(String currentUsername) {
        return usersRepository.findByEmail(currentUsername).orElseThrow(()->new UsernameNotFoundException("user no found"));
    }


    //for REST API Changes
    public CurrentUserResponse getCurrentUserResponse() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {
            throw new UsernameNotFoundException("User is not authenticated");
        }

        String email = authentication.getName();

        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        CurrentUserResponse response = new CurrentUserResponse();

        response.setUserId(user.getUserId());
        response.setEmail(user.getEmail());
        response.setRole(user.getUserTypeId().getUserTypeName());

        int userTypeId = user.getUserTypeId().getUserTypeId();

        if (userTypeId == 2) {

            JobSeekerProfile profile = jobSeekerProfileRepository
                    .findById(user.getUserId())
                    .orElseThrow(() ->
                            new UsernameNotFoundException("Job seeker profile not found"));

            JobSeekerProfileResponse profileResponse =
                    new JobSeekerProfileResponse();

            profileResponse.setFirstName(profile.getFirstName());
            profileResponse.setLastName(profile.getLastName());
            profileResponse.setCity(profile.getCity());
            profileResponse.setState(profile.getState());
            profileResponse.setCountry(profile.getCountry());
            profileResponse.setWorkAuthorization(profile.getWorkAuthorization());
            profileResponse.setEmploymentType(profile.getEmploymentType());
            profileResponse.setResume(profile.getResume());
            profileResponse.setProfilePhoto(profile.getProfilePhoto());

            response.setProfile(profileResponse);

        } else if (userTypeId == 1) {

            RecruiterProfile profile = recruiterProfileRepository
                    .findById(user.getUserId())
                    .orElseThrow(() ->
                            new UsernameNotFoundException("Recruiter profile not found"));

            RecruiterProfileResponse profileResponse =
                    new RecruiterProfileResponse();

            profileResponse.setFirstName(profile.getFirstName());
            profileResponse.setLastName(profile.getLastName());
            profileResponse.setCity(profile.getCity());
            profileResponse.setState(profile.getState());
            profileResponse.setCountry(profile.getCountry());
            profileResponse.setCompany(profile.getCompany());
            profileResponse.setProfilePhoto(profile.getProfilePhoto());

            response.setProfile(profileResponse);

        } else {
            throw new IllegalStateException("Unsupported user type");
        }

        return response;
    }

//    @Transactional
//    public CurrentUserResponse updateJobSeekerProfile(
//            JobSeekerProfileUpdateRequest request) {
//        // Update Job Seeker profile
//        return null;
//    }

//    @Transactional
//    public CurrentUserResponse updateRecruiterProfile(
//            RecruiterProfileUpdateRequest request) {
//        // Update Recruiter profile
//        return null;
//    }


    @Transactional
    public JobSeekerProfileResponse updateJobSeekerProfile(
            JobSeekerProfileUpdateRequest request) {

        // 1. Get the currently authenticated user
        Users user = getCurrentUser();

        if (user == null) {
            throw new UsernameNotFoundException("User not authenticated");
        }

        // 2. Verify that the user is a Job Seeker
        int userTypeId = user.getUserTypeId().getUserTypeId();

        if (userTypeId != 2) {
            throw new AccessDeniedException(
                    "Only Job Seekers can update this profile");
        }

        // 3. Find the Job Seeker profile using the authenticated user's ID
        JobSeekerProfile profile =
                jobSeekerProfileRepository.findById(user.getUserId())
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Job Seeker profile not found"));



        // 4. Update editable fields
        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setCountry(request.getCountry());
        profile.setWorkAuthorization(request.getWorkAuthorization());
        profile.setEmploymentType(request.getEmploymentType());

        // Replace the existing skills with the submitted skills
        if (profile.getSkills() == null) {
            profile.setSkills(new ArrayList<>());
        } else {
            // Remove existing skills.
            // orphanRemoval = true will delete their database rows.
            profile.getSkills().clear();
        }

        // Add the newly submitted skills
        if (request.getSkills() != null) {

            for (SkillUpdateRequest skillRequest : request.getSkills()) {

                Skills skill = new Skills();

                skill.setName(skillRequest.getName());
                skill.setExperienceLevel(skillRequest.getExperienceLevel());
                skill.setYearsOfExperience(
                        skillRequest.getYearsOfExperience()
                );

                // Set the owning side of the relationship
                skill.setJobSeekerProfil(profile);

                profile.getSkills().add(skill);
            }
        }

        // 5. Save the updated profile
        jobSeekerProfileRepository.save(profile);

        // 6. Return a safe response DTO
        JobSeekerProfileResponse response = new JobSeekerProfileResponse();

        response.setFirstName(profile.getFirstName());
        response.setLastName(profile.getLastName());
        response.setCity(profile.getCity());
        response.setState(profile.getState());
        response.setCountry(profile.getCountry());
        response.setWorkAuthorization(profile.getWorkAuthorization());
        response.setEmploymentType(profile.getEmploymentType());
        response.setResume(profile.getResume());
        response.setProfilePhoto(profile.getProfilePhoto());

        List<SkillResponse> skillResponses = profile.getSkills()
                .stream()
                .map(skill -> new SkillResponse(
                        skill.getName(),
                        skill.getExperienceLevel(),
                        skill.getYearsOfExperience()
                ))
                .toList();

        response.setSkills(skillResponses);


        return response;
    }

    @Transactional
    public RecruiterProfileResponse updateRecruiterProfile(
            RecruiterProfileUpdateRequest request) {

        // Get the authenticated user from the JWT SecurityContext
        Users user = getCurrentUser();

        if (user == null) {
            throw new UsernameNotFoundException("User not authenticated");
        }

        // Verify that the authenticated user is a Recruiter
        int userTypeId = user.getUserTypeId().getUserTypeId();

        if (userTypeId != 1) {
            throw new AccessDeniedException(
                    "Only Recruiters can update this profile");
        }

        // Find the Recruiter profile using the authenticated user's ID
        RecruiterProfile profile =
                recruiterProfileRepository.findById(user.getUserId())
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Recruiter profile not found"));

        // Update editable fields
        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setCountry(request.getCountry());
        profile.setCompany(request.getCompany());

        recruiterProfileRepository.save(profile);

        // Return response DTO, not the JPA entity
        RecruiterProfileResponse response = new RecruiterProfileResponse();

        response.setFirstName(profile.getFirstName());
        response.setLastName(profile.getLastName());
        response.setCity(profile.getCity());
        response.setState(profile.getState());
        response.setCountry(profile.getCountry());
        response.setCompany(profile.getCompany());
        response.setProfilePhoto(profile.getProfilePhoto());

        return response;
    }


}
