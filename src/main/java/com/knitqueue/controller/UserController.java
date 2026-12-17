package com.knitqueue.controller;

import com.knitqueue.dto.CreateUserRequest;
import com.knitqueue.dto.UserResponse;
import com.knitqueue.entity.AppUser;
import com.knitqueue.service.AppUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {
    private final AppUserService appUserService;

    public UserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> addUser(@RequestBody CreateUserRequest createUserRequest) {
        AppUser savedUser = appUserService.save(
                createUserRequest.email(),
                createUserRequest.password(),
                createUserRequest.firstName());

        UserResponse response = toUserResponse(savedUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/users/me")
    public UserResponse getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        AppUser appUser = appUserService.findByEmail(email);
        return toUserResponse(appUser);
    }


    // helper method to extract the mapping logic
    private UserResponse toUserResponse(AppUser appUser) {
        return new UserResponse(
                appUser.getUserId(),
                appUser.getEmail(),
                appUser.getFirstName()
        );
    }


}
