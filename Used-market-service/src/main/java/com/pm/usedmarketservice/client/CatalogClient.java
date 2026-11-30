package com.pm.usedmarketservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pm.usedmarketservice.exception.ExternalServiceException;
import com.pm.usedmarketservice.exception.InvalidListingException;
import com.pm.usedmarketservice.model.ProductType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CatalogClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CatalogItem(Long id, String brand, String model) {}

    private final RestClient personalAudio;
    private final RestClient player;

    public CatalogClient(@Value("${catalog.personal-audio-url}") String personalAudioUrl,
                         @Value("${catalog.player-url}") String playerUrl) {
        this.personalAudio = RestClients.build(personalAudioUrl);
        this.player = RestClients.build(playerUrl);
    }

    /** Confirms the product exists, using the caller's own token. */
    public CatalogItem find(ProductType type, long productId, String bearerToken) {
        RestClient client = (type == ProductType.PLAYER) ? player : personalAudio;
        String path = switch (type) {
            case EARPHONE -> "/iem/{id}";
            case HEADPHONE -> "/hp/{id}";
            case PLAYER -> "/player/{id}";
        };
        try {
            CatalogItem item = client.get()
                    .uri(path, productId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .body(CatalogItem.class);
            if (item == null || item.brand() == null || item.model() == null) {
                throw new ExternalServiceException("Catalog returned an incomplete item");
            }
            return item;
        } catch (HttpClientErrorException.NotFound e) {
            throw new InvalidListingException("That product is not in the catalog");
        } catch (RestClientException e) {
            throw new ExternalServiceException("Catalog service is unavailable or refused the request");
        }
    }
}