package com.ankit.jobportal.controller.api;

import com.ankit.jobportal.dto.user.CurrentUserResponse;
import com.ankit.jobportal.services.UsersService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}