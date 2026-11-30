package com.pm.usedmarketservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pm.usedmarketservice.exception.ExternalServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UserClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Profile(String userId, String userName, String country) {}

    private final RestClient client;

    public UserClient(@Value("${user.service-url}") String baseUrl) {
        this.client = RestClients.build(baseUrl);
    }

    /** The caller's own profile (User-service creates it on first call). */
    public Profile me(String bearerToken) {
        try {
            Profile profile = client.get()
                    .uri("/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .body(Profile.class);
            if (profile == null || profile.userName() == null) {
                throw new ExternalServiceException("User service returned an incomplete profile");
            }
            return profile;
        } catch (RestClientException e) {
            throw new ExternalServiceException("User service is unavailable");
        }
    }
}