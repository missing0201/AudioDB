package com.pm.personalaudioservice.request;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CatalogRequestRepository extends JpaRepository<CatalogRequest, Long> {
    List<CatalogRequest> findByRequesterIdOrderByCreatedAtDesc(String requesterId);
    List<CatalogRequest> findByStatusOrderByCreatedAtAsc(CatalogRequest.Status status);
    List<CatalogRequest> findAllByOrderByCreatedAtDesc();
}
