package com.pm.personalaudioservice.mapper.earphones;

import com.pm.personalaudioservice.dto.earphones.EarphoneDriverResponseDTO;
import com.pm.personalaudioservice.model.Driver;

public class EarphoneDriverMapper {
    public static EarphoneDriverResponseDTO toDTO(Driver driver) {
        EarphoneDriverResponseDTO earphoneDriverResponseDTO = new EarphoneDriverResponseDTO();
        earphoneDriverResponseDTO.setDriverTypeName(driver.getDriverType().getName());
        earphoneDriverResponseDTO.setQuantity(driver.getQuantity());
        return earphoneDriverResponseDTO;
    }
}
