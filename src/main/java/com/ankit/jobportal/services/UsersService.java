package com.ankit.jobportal.services;


import com.ankit.jobportal.entity.JobSeekerProfile;
import com.ankit.jobportal.entity.RecruiterProfile;
import com.ankit.jobportal.entity.Users;
import com.ankit.jobportal.repository.JobSeekerProfileRepository;
import com.ankit.jobportal.repository.RecruiterProfileRepository;
import com.ankit.jobportal.repository.UsersRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.ankit.jobportal.dto.user.JobSeekerProfileResponse;
import com.ankit.jobportal.dto.user.RecruiterProfileResponse;
import com.ankit.jobportal.dto.user.CurrentUserResponse;

import java.security.Security;
import java.sql.SQLOutput;
import java.util.Date;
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

}
