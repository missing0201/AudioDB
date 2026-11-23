package com.pm.soundsignatureservice.repo;

import com.pm.soundsignatureservice.model.SignatureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignatureRepository extends JpaRepository<SignatureEntity,Long> {
}
