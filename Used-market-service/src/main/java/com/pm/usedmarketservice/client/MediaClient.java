package com.pm.usedmarketservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pm.usedmarketservice.exception.ExternalServiceException;
import com.pm.usedmarketservice.exception.InvalidListingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class MediaClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MediaInfo(UUID id, String purpose, String status) {}

    private final RestClient client;

    public MediaClient(@Value("${media.service-url}") String baseUrl) {
        this.client = RestClients.build(baseUrl);
    }

    /**
     * Marks an upload as READY. Media-service only allows the owner, so this also proves
     * the asset exists and belongs to the caller.
     */
    public MediaInfo confirm(UUID assetId, String expectedPurpose, String bearerToken) {
        try {
            MediaInfo info = client.post()
                    .uri("/media/{id}/confirm", assetId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .body(MediaInfo.class);
            if (info == null || !expectedPurpose.equals(info.purpose())) {
                throw new InvalidListingException("File " + assetId + " is not a " + expectedPurpose);
            }
            return info;
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.Forbidden e) {
            throw new InvalidListingException("File " + assetId + " was not found or is not yours");
        } catch (RestClientException e) {
            throw new ExternalServiceException("Media service is unavailable");
        }
    }

    /** Lets another user read a private asset (used for postage proof in phase 3). */
    public void grant(UUID assetId, String userId, String bearerToken) {
        try {
            client.post()
                    .uri("/media/{id}/grants", assetId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .body(java.util.Map.of("userId", userId))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.Forbidden e) {
            throw new InvalidListingException("File " + assetId + " was not found or is not yours");
        } catch (RestClientException e) {
            throw new ExternalServiceException("Media service is unavailable");
        }
    }
}