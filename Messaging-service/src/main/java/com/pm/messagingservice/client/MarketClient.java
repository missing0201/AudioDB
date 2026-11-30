package com.pm.messagingservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pm.messagingservice.exception.ExternalServiceException;
import com.pm.messagingservice.exception.InvalidMessageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
public class MarketClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ListingInfo(Long id, Product product, String price, String currency, List<Photo> photos) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Product(String brand, String model) {}

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Photo(UUID id) {}

        public String title() {
            return product == null ? "Listing " + id : product.brand() + " " + product.model();
        }

        public UUID firstPhoto() {
            return photos == null || photos.isEmpty() ? null : photos.get(0).id();
        }
    }

    private final RestClient client;

    public MarketClient(@Value("${market.service-url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public ListingInfo listing(long listingId) {
        try {
            ListingInfo info = client.get().uri("/listings/{id}", listingId).retrieve().body(ListingInfo.class);
            if (info == null) throw new ExternalServiceException("Market service returned nothing");
            return info;
        } catch (HttpClientErrorException.NotFound e) {
            throw new InvalidMessageException("That listing does not exist");
        } catch (RestClientException e) {
            throw new ExternalServiceException("Market service is unavailable");
        }
    }
}