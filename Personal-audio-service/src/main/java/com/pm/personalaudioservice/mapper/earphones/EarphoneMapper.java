package com.pm.personalaudioservice.mapper.earphones;

import com.pm.personalaudioservice.dto.earphones.EarphoneDriverResponseDTO;
import com.pm.personalaudioservice.dto.earphones.EarphoneRequestDTO;
import com.pm.personalaudioservice.dto.earphones.EarphoneResponseDTO;
import com.pm.personalaudioservice.model.Earphone;
import com.pm.personalaudioservice.model.Driver;

import java.util.ArrayList;
import java.util.List;

public class EarphoneMapper {
    //Take in an Earphone and returns the corresponding earphone data into a DTO
    public static EarphoneResponseDTO toDTO(Earphone earphone){
        EarphoneResponseDTO earphoneDTO = new EarphoneResponseDTO();

        earphoneDTO.setId(earphone.getId());
        earphoneDTO.setBrandId(earphone.getBrand().getId());
        earphoneDTO.setBrand(earphone.getBrand().getName());
        earphoneDTO.setModel(earphone.getModel());
        earphoneDTO.setMsrp(earphone.getMsrp());
        earphoneDTO.setImageUrl(earphone.getImageUrl());

        List<EarphoneDriverResponseDTO> earphoneDrivers = new ArrayList<>();
        for(Driver driver : earphone.getDrivers()){
            EarphoneDriverResponseDTO earphoneDriverResponseDTO = new EarphoneDriverResponseDTO();
            earphoneDriverResponseDTO.setDriverTypeName(driver.getDriverType().getName());
            earphoneDriverResponseDTO.setQuantity(driver.getQuantity());
            earphoneDrivers.add(earphoneDriverResponseDTO);
        }

        earphoneDTO.setDrivers(earphoneDrivers);

        return earphoneDTO;
    }

    //Take in a DTO and returns the corresponding earphone
    public static Earphone toModel(EarphoneRequestDTO earphoneRequestDTO){
        Earphone earphone = new Earphone();
        earphone.setModel(earphoneRequestDTO.getModel());
        earphone.setMsrp(earphoneRequestDTO.getMsrp());
        earphone.setImageUrl(earphoneRequestDTO.getImageUrl());
        return earphone;
    }
}
