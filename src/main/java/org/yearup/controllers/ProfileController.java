package org.yearup.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.dto.UpdateProfileRequest;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController {
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    @GetMapping("")
    public Profile getUserProfile(Principal principal) {
        int userId = getUserId(principal);
        Profile profile = profileService.getProfileByUserId(userId);

        if (profile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return profile;
    }

    @PutMapping("")
    public Profile updateProfile(Principal principal, @Valid @RequestBody UpdateProfileRequest updateProfileRequest) {
        int userId = getUserId(principal);

        Profile updatedProfile = profileService.update(userId, updateProfileRequest);

        if (updatedProfile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return updatedProfile;
    }


    private int getUserId(Principal principal) {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return user.getId();
    }
}
