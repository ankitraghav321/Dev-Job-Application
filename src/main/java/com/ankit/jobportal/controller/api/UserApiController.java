package com.ankit.jobportal.controller.api;

import com.ankit.jobportal.dto.user.*;
import com.ankit.jobportal.services.UsersService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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


    @PutMapping("/me/recruiter-profile")
    @PreAuthorize("hasAuthority('Recruiter')")
    public ResponseEntity<RecruiterProfileResponse> updateRecruiterProfile(
            @RequestBody RecruiterProfileUpdateRequest request) {

        RecruiterProfileResponse response =
                usersService.updateRecruiterProfile(request);

        return ResponseEntity.ok(response);
    }


}