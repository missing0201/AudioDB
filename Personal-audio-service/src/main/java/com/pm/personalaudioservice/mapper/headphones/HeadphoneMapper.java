package com.pm.personalaudioservice.mapper.headphones;

import com.pm.personalaudioservice.dto.headphones.HeadphoneDriverResponseDTO;
import com.pm.personalaudioservice.dto.headphones.HeadphoneRequestDTO;
import com.pm.personalaudioservice.dto.headphones.HeadphoneResponseDTO;
import com.pm.personalaudioservice.model.Driver;
import com.pm.personalaudioservice.model.Headphone;

import java.util.ArrayList;
import java.util.List;

public class HeadphoneMapper {

    public static HeadphoneResponseDTO toDTO(Headphone headphone){
        HeadphoneResponseDTO headphoneDTO = new HeadphoneResponseDTO();
        headphoneDTO.setId(headphone.getId());
        headphoneDTO.setBrandId(headphone.getBrand().getId());
        headphoneDTO.setBrand(headphone.getBrand().getName());
        headphoneDTO.setModel(headphone.getModel());
        headphoneDTO.setMsrp(headphone.getMsrp());
        headphoneDTO.setImageUrl(headphone.getImageUrl());

        List<HeadphoneDriverResponseDTO> headphoneDrivers = new ArrayList<>();
        for(Driver driver : headphone.getDrivers()){
            HeadphoneDriverResponseDTO headphoneDriverDTO = new HeadphoneDriverResponseDTO();
            headphoneDriverDTO.setDriverTypeName(driver.getDriverType().getName());
            headphoneDriverDTO.setQuantity(driver.getQuantity());
            headphoneDrivers.add(headphoneDriverDTO);
        }

        headphoneDTO.setDrivers(headphoneDrivers);
        return headphoneDTO;
    }

    public static Headphone toModel(HeadphoneRequestDTO headphoneRequestDTO){
        Headphone headphone = new Headphone();
        headphone.setModel(headphoneRequestDTO.getModel());
        headphone.setMsrp(headphoneRequestDTO.getMsrp());
        headphone.setImageUrl(headphoneRequestDTO.getImageUrl());
        return headphone;
    }
}
