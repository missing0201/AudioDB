package com.pm.personalaudioservice.repository;

import com.pm.personalaudioservice.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver,Long> {
    public boolean existsByEarphoneIdAndDriverTypeId(Long earphoneId,Long driverTypeId);
}
