package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.dto.UpdateProfileRequest;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService {
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public Profile getProfileByUserId(int userId) {
        return profileRepository.findById(userId).orElse(null);
    }

    public Profile create(Profile profile) {
        return profileRepository.save(profile);
    }

    public Profile update(int userId, UpdateProfileRequest updateProfileRequest) {
        Profile existingProfile = profileRepository.findById(userId).orElse(null);

        if (existingProfile == null) {
            return null;
        }

        existingProfile.setFirstName(updateProfileRequest.firstName());
        existingProfile.setLastName(updateProfileRequest.lastName());
        existingProfile.setPhone(updateProfileRequest.phone());
        existingProfile.setEmail(updateProfileRequest.email());
        existingProfile.setAddress(updateProfileRequest.address());
        existingProfile.setCity(updateProfileRequest.city());
        existingProfile.setState(updateProfileRequest.state());
        existingProfile.setZip(updateProfileRequest.zip());
        return profileRepository.save(existingProfile);
    }
}
