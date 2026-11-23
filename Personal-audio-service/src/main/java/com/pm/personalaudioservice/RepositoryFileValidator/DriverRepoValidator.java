package com.pm.personalaudioservice.RepositoryFileValidator;

import com.pm.personalaudioservice.exception.DriverNotFoundException;
import com.pm.personalaudioservice.model.DriverType;
import com.pm.personalaudioservice.repository.DriverTypeRepository;
import org.springframework.stereotype.Component;

@Component
public class DriverRepoValidator {
    private DriverTypeRepository driverTypeRepository;
    public DriverRepoValidator(DriverTypeRepository driverTypeRepository) {
        this.driverTypeRepository = driverTypeRepository;
    }

    public DriverType FindDriverTypeById(Long id){
        return driverTypeRepository.findById(id)
                .orElseThrow(() -> new DriverNotFoundException("Driver Type Not Found"));
    }

}
