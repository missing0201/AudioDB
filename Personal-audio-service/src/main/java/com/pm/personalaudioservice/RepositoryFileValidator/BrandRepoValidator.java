package com.pm.personalaudioservice.RepositoryFileValidator;

import com.pm.personalaudioservice.dto.earphones.EarphoneRequestDTO;
import com.pm.personalaudioservice.dto.headphones.HeadphoneRequestDTO;
import com.pm.personalaudioservice.exception.BrandNotFoundException;
import com.pm.personalaudioservice.model.Brand;
import com.pm.personalaudioservice.repository.BrandRepository;
import org.springframework.stereotype.Component;

@Component
public class BrandRepoValidator {

    private BrandRepository brandRepository;

    public BrandRepoValidator(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    public Brand validateBrand(EarphoneRequestDTO earphoneRequestDTO){
        Brand brand = brandRepository.findById(earphoneRequestDTO.getBrandId())
                .orElseThrow(() -> new BrandNotFoundException("Brand not found"));

        return brand;
    }

    public Brand validateBrand(HeadphoneRequestDTO headphoneRequestDTO){
        Brand brand = brandRepository.findById(headphoneRequestDTO.getBrandId())
                .orElseThrow(() -> new BrandNotFoundException("Brand not found"));

        return brand;
    }

}
