package com.pm.usedmarketservice.service;

import com.pm.usedmarketservice.client.CatalogClient;
import com.pm.usedmarketservice.client.MediaClient;
import com.pm.usedmarketservice.client.UserClient;
import com.pm.usedmarketservice.dto.request.CreateListingRequest;
import com.pm.usedmarketservice.dto.request.PatchListingRequest;
import com.pm.usedmarketservice.dto.response.ListingResponse;
import com.pm.usedmarketservice.dto.response.PageResponse;
import com.pm.usedmarketservice.exception.*;
import com.pm.usedmarketservice.model.*;
import com.pm.usedmarketservice.repository.ListingRepository;
import com.pm.usedmarketservice.repository.TradeRepository;
import com.pm.usedmarketservice.util.MoneyUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ListingService {

    private static final int MAX_PHOTOS = 5;
    private static final Set<String> COUNTRIES = Set.of(Locale.getISOCountries());

    private final ListingRepository listings;
    private final CatalogClient catalog;
    private final UserClient users;
    private final MediaClient media;
    private final TradeRepository trades;

    public ListingService(ListingRepository listings, CatalogClient catalog,
                          UserClient users, MediaClient media,  TradeRepository trades) {
        this.listings = listings;
        this.catalog = catalog;
        this.users = users;
        this.media = media;
        this.trades = trades;
    }

    /**
     * Deliberately not @Transactional: the calls to other services happen first,
     * and the database is only touched by the single save at the end.
     */
    public ListingResponse create(CreateListingRequest r, String userId, String token) {
        List<UUID> photos = r.photoAssetIds() == null ? List.of()
                : r.photoAssetIds().stream().distinct().toList();
        if (photos.size() > MAX_PHOTOS) {
            throw new InvalidListingException("A listing can have at most " + MAX_PHOTOS + " photos");
        }

        String currency = MoneyUtil.currency(r.currency()).getCurrencyCode();
        long priceMinor = MoneyUtil.toMinor(r.price(), currency);

        CatalogClient.CatalogItem item = catalog.find(r.productType(), r.productId(), token);
        UserClient.Profile profile = users.me(token);
        String country = resolveCountry(r.country(), profile.country());

        for (UUID photo : photos) {
            media.confirm(photo, "LISTING_PHOTO", token);
        }

        Listing l = new Listing();
        l.setSellerId(userId);
        l.setSellerName(profile.userName());
        l.setProductType(r.productType());
        l.setProductId(item.id() != null ? item.id() : r.productId());
        l.setProductBrand(item.brand());
        l.setProductModel(item.model());
        l.setDescription(r.description());
        l.setItemCondition(r.condition());
        l.setPriceMinor(priceMinor);
        l.setCurrency(currency);
        l.setCountry(country);
        l.setCity(r.city().trim());
        l.setStatus(ListingStatus.ACTIVE);
        l.getPhotoAssetIds().addAll(photos);
        return ListingResponse.from(listings.save(l));
    }

    @Transactional
    public ListingResponse update(Long id, PatchListingRequest r, String userId, boolean admin, String token) {
        Listing l = find(id);
        requireOwnerOrAdmin(l, userId, admin);
        if (l.getStatus() != ListingStatus.ACTIVE) {
            throw new ListingStateException("Only active listings can be edited");
        }

        if (r.description() != null) l.setDescription(r.description());
        if (r.condition() != null) l.setItemCondition(r.condition());

        if ((r.price() != null || r.currency() != null) && trades.existsByListingId(id)) {
            throw new ListingStateException("The price cannot change once someone has requested this item");
        }

        if (r.price() != null || r.currency() != null) {
            String currency = r.currency() != null
                    ? MoneyUtil.currency(r.currency()).getCurrencyCode() : l.getCurrency();
            if (r.price() == null && !currency.equals(l.getCurrency())) {
                throw new InvalidListingException("Send a new price when changing the currency");
            }
            BigDecimal amount = r.price() != null ? r.price()
                    : new BigDecimal(MoneyUtil.toMajorString(l.getPriceMinor(), l.getCurrency()));
            l.setPriceMinor(MoneyUtil.toMinor(amount, currency));
            l.setCurrency(currency);
        }
        if (r.country() != null) l.setCountry(resolveCountry(r.country(), null));
        if (r.city() != null && !r.city().isBlank()) l.setCity(r.city().trim());

        if (r.photoAssetIds() != null) {
            List<UUID> photos = r.photoAssetIds().stream().distinct().toList();
            if (photos.size() > MAX_PHOTOS) {
                throw new InvalidListingException("A listing can have at most " + MAX_PHOTOS + " photos");
            }
            // Photos already on the listing were confirmed when they were added; only new ones need it
            for (UUID photo : photos) {
                if (!l.getPhotoAssetIds().contains(photo)) {
                    media.confirm(photo, "LISTING_PHOTO", token);
                }
            }
            l.getPhotoAssetIds().clear();
            l.getPhotoAssetIds().addAll(photos);
        }
        return ListingResponse.from(l);   // changes are saved when the transaction commits
    }

    @Transactional
    public void cancel(Long id, String userId, boolean admin) {
        Listing l = find(id);
        requireOwnerOrAdmin(l, userId, admin);
        if (l.getStatus() == ListingStatus.SOLD) {
            throw new ListingStateException("A sold listing cannot be cancelled");
        }
        if (l.getStatus() == ListingStatus.RESERVED && !admin) {
            throw new ListingStateException("Cancel the trade first");
        }
        l.setStatus(ListingStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public ListingResponse get(Long id) {
        return ListingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> search(ProductType productType, Long productId,
                                                ItemCondition condition, String country,
                                                String currency, BigDecimal minPrice, BigDecimal maxPrice,
                                                ListingStatus status, int page, int size, String sort) {
        String currencyCode = currency == null || currency.isBlank() ? null
                : MoneyUtil.currency(currency).getCurrencyCode();
        Long minMinor = null;
        Long maxMinor = null;
        if (minPrice != null || maxPrice != null) {
            if (currencyCode == null) {
                throw new InvalidListingException("currency is required when filtering by price");
            }
            if (minPrice != null) minMinor = MoneyUtil.toMinor(minPrice, currencyCode);
            if (maxPrice != null) maxMinor = MoneyUtil.toMinor(maxPrice, currencyCode);
        }
        String countryCode = country == null || country.isBlank() ? null
                : country.trim().toUpperCase(Locale.ROOT);

        // Whitelisted sorts only. Price sorting is only meaningful together with a currency filter.
        Sort order = switch (sort == null ? "newest" : sort) {
            case "price_asc" -> Sort.by(Sort.Order.asc("priceMinor"), Sort.Order.desc("id"));
            case "price_desc" -> Sort.by(Sort.Order.desc("priceMinor"), Sort.Order.desc("id"));
            case "newest" -> Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
            default -> throw new InvalidListingException("sort must be newest, price_asc or price_desc");
        };
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), order);

        Page<Listing> result = listings.findAll(
                ListingSpecifications.filter(productType, productId, condition, countryCode, currencyCode,
                        minMinor, maxMinor, status == null ? ListingStatus.ACTIVE : status),
                pageable);
        return new PageResponse<>(
                result.map(ListingResponse::from).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    // ---- helpers ----

    private Listing find(Long id) {
        return listings.findById(id).orElseThrow(() -> new ListingNotFoundException(id));
    }

    private void requireOwnerOrAdmin(Listing l, String userId, boolean admin) {
        if (!admin && !l.getSellerId().equals(userId)) {
            throw new NotAllowedException("Only the seller can do this");
        }
    }

    private String resolveCountry(String requested, String profileCountry) {
        String c = (requested != null && !requested.isBlank()) ? requested : profileCountry;
        if (c == null || c.isBlank()) {
            throw new InvalidListingException("country is required (set it on your profile or send it)");
        }
        c = c.trim().toUpperCase(Locale.ROOT);
        if (!COUNTRIES.contains(c)) throw new InvalidListingException("Unknown country code: " + c);
        return c;
    }
}