
package com.ankit.jobportal.controller.api;

import com.ankit.jobportal.dto.auth.AuthRequest;
import com.ankit.jobportal.dto.auth.AuthResponse;
import com.ankit.jobportal.dto.auth.RegisterRequest;
import com.ankit.jobportal.entity.Users;
import com.ankit.jobportal.entity.UsersType;
import com.ankit.jobportal.security.JwtService;

import com.ankit.jobportal.services.UsersService;
import com.ankit.jobportal.services.UsersTypeService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsersService usersService;
    private final UsersTypeService usersTypeService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService, UsersService usersService, UsersTypeService usersTypeService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usersService = usersService;
        this.usersTypeService = usersTypeService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        String token = jwtService.generateToken(
                (org.springframework.security.core.userdetails.UserDetails)
                        authentication.getPrincipal()
        );

        AuthResponse response = new AuthResponse(
                token,
                "Bearer",
                900
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequest request) {

        // 1. Check whether email is already registered
        if (usersService.getUserByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // 2. Validate the requested role
        Integer userTypeId = request.getUserTypeId();

        if (userTypeId == null || (userTypeId != 1 && userTypeId != 2)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid user type. Allowed IDs: 1 (Recruiter), 2 (Job Seeker)"
            );
        }

        // 3. Fetch the role entity from the database
        UsersType usersType = usersTypeService.findById(userTypeId);

        // 4. Create the user entity
        Users user = new Users();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setUserTypeId(usersType);

        // 5. Save user and create the corresponding profile
        usersService.addNew(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("message", "Registration successful"));
    }


}
