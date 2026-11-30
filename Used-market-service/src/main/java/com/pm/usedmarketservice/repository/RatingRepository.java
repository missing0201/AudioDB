package com.pm.usedmarketservice.repository;

import com.pm.usedmarketservice.model.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    boolean existsByTradeIdAndRaterId(Long tradeId, String raterId);

    Page<Rating> findByRateeIdOrderByCreatedAtDesc(String rateeId, Pageable pageable);

    long countByRateeId(String rateeId);

    @Query("select avg(r.stars) from Rating r where r.rateeId = :userId")
    Double averageFor(@Param("userId") String userId);
}