package com.pm.userservice.service;

import com.pm.userservice.dto.UpdateProfileRequest;
import com.pm.userservice.model.UserProfile;
import com.pm.userservice.repository.UserProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class UserProfileService {

    private final UserProfileRepository repo;

    public UserProfileService(UserProfileRepository repo) {
        this.repo = repo;
    }

    public UserProfile getOrCreate(String auth0Id) {
        return repo.findByAuth0Id(auth0Id).orElseGet(() -> create(auth0Id));
    }

    public UserProfile getByAuth0Id(String auth0Id) {
        return repo.findByAuth0Id(auth0Id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public UserProfile update(String auth0Id, UpdateProfileRequest req) {
        UserProfile p = getOrCreate(auth0Id);
        p.setUserName(req.displayName());
        p.setBio(req.bio());
        p.setAvatarUrl(req.avatarUrl());
        p.setCountry(req.country());
        return repo.save(p);
    }

    private UserProfile create(String auth0Id) {
        try {
            UserProfile p = new UserProfile();
            p.setAuth0Id(auth0Id);
            p.setUserName("audiophile-" + UUID.randomUUID().toString().substring(0, 6));
            return repo.saveAndFlush(p);
        } catch (DataIntegrityViolationException raced) {
            return repo.findByAuth0Id(auth0Id).orElseThrow(() -> raced);
        }
    }
}