package com.pm.personalaudioservice.request;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CatalogRequestService {

    private static final int MAX_PENDING_PER_USER = 20;   // keeps one account from flooding the queue

    private final CatalogRequestRepository requests;

    public CatalogRequestService(CatalogRequestRepository requests) {
        this.requests = requests;
    }

    @Transactional
    public CatalogRequestDTOs.Response create(CatalogRequestDTOs.Create c, String userId) {
        if (c.requestType() == CatalogRequest.Type.ADD && (isBlank(c.brand()) || isBlank(c.model()))) {
            throw new CatalogRequestException(HttpStatus.BAD_REQUEST, "A new model needs a brand and a model name");
        }
        if (c.requestType() == CatalogRequest.Type.CHANGE && c.productId() == null) {
            throw new CatalogRequestException(HttpStatus.BAD_REQUEST, "Choose the model you want changed");
        }
        long pending = requests.findByRequesterIdOrderByCreatedAtDesc(userId).stream()
                .filter(r -> r.getStatus() == CatalogRequest.Status.PENDING).count();
        if (pending >= MAX_PENDING_PER_USER) {
            throw new CatalogRequestException(HttpStatus.TOO_MANY_REQUESTS,
                    "You have " + pending + " requests waiting for review; please wait for some to be answered");
        }

        CatalogRequest r = new CatalogRequest();
        r.setKind(c.kind());
        r.setRequestType(c.requestType());
        r.setProductId(c.requestType() == CatalogRequest.Type.CHANGE ? c.productId() : null);
        r.setBrand(trimToNull(c.brand()));
        r.setModel(trimToNull(c.model()));
        r.setMsrp(c.msrp());
        r.setDetails(c.details().trim());
        r.setRequesterId(userId);
        r.setStatus(CatalogRequest.Status.PENDING);
        r.setCreatedAt(Instant.now());
        return CatalogRequestDTOs.Response.from(requests.save(r));
    }

    @Transactional(readOnly = true)
    public List<CatalogRequestDTOs.Response> mine(String userId) {
        return requests.findByRequesterIdOrderByCreatedAtDesc(userId).stream()
                .map(CatalogRequestDTOs.Response::from).toList();
    }

    /** status null = every request, newest first; a status = that queue, oldest first. */
    @Transactional(readOnly = true)
    public List<CatalogRequestDTOs.Response> list(CatalogRequest.Status status) {
        List<CatalogRequest> found = status == null
                ? requests.findAllByOrderByCreatedAtDesc()
                : requests.findByStatusOrderByCreatedAtAsc(status);
        return found.stream().map(CatalogRequestDTOs.Response::from).toList();
    }

    @Transactional
    public CatalogRequestDTOs.Response review(Long id, boolean approve, String note, String adminId) {
        CatalogRequest r = requests.findById(id)
                .orElseThrow(() -> new CatalogRequestException(HttpStatus.NOT_FOUND, "Request " + id + " not found"));
        if (r.getStatus() != CatalogRequest.Status.PENDING) {
            throw new CatalogRequestException(HttpStatus.CONFLICT, "This request was already " + r.getStatus().name().toLowerCase());
        }
        r.setStatus(approve ? CatalogRequest.Status.APPROVED : CatalogRequest.Status.REJECTED);
        r.setAdminNote(trimToNull(note));
        r.setReviewerId(adminId);
        r.setReviewedAt(Instant.now());
        return CatalogRequestDTOs.Response.from(r);
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
    private static String trimToNull(String s) { return isBlank(s) ? null : s.trim(); }
}
