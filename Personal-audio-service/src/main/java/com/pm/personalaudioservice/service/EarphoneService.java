package com.pm.personalaudioservice.service;

import com.pm.personalaudioservice.RepositoryFileValidator.BrandRepoValidator;
import com.pm.personalaudioservice.RepositoryFileValidator.DriverRepoValidator;
import com.pm.personalaudioservice.RepositoryFileValidator.earphones.EarphoneRepoValidator;
import com.pm.personalaudioservice.dto.Signature.SignatureRequestDTO;
import com.pm.personalaudioservice.dto.Signature.SignatureResponseDTO;
import com.pm.personalaudioservice.dto.earphones.EarphoneDriverRequestDTO;
import com.pm.personalaudioservice.dto.earphones.EarphoneRequestDTO;
import com.pm.personalaudioservice.dto.earphones.EarphoneResponseDTO;
import com.pm.personalaudioservice.exception.DriverFieldNullException;
import com.pm.personalaudioservice.exception.DriverTypeDuplicateException;
import com.pm.personalaudioservice.grpc.SoundSignatureGrpcClient;
import com.pm.personalaudioservice.mapper.earphones.EarphoneMapper;
import com.pm.personalaudioservice.mapper.SignatureMapper;
import com.pm.personalaudioservice.model.Brand;
import com.pm.personalaudioservice.model.Earphone;
import com.pm.personalaudioservice.model.Driver;
import com.pm.personalaudioservice.repository.DriverRepository;
import com.pm.personalaudioservice.repository.DriverTypeRepository;
import com.pm.personalaudioservice.repository.EarphoneRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import sound_signature.*;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EarphoneService {
    private EarphoneRepository earphoneRepository;
    private DriverTypeRepository driverTypeRepository;
    private SoundSignatureGrpcClient soundSignatureGrpcClient;
    private BrandRepoValidator brandRepoValidator;
    private EarphoneRepoValidator earphoneRepoValidator;
    private DriverRepoValidator driverRepoValidator;
    private DriverRepository driverRepository;

    public EarphoneService(
                EarphoneRepository earphoneRepository,
                DriverTypeRepository driverTypeRepository,
                SoundSignatureGrpcClient soundSignatureGrpcClient,
                BrandRepoValidator brandRepoValidator,
                EarphoneRepoValidator earphoneRepoValidator,
                DriverRepoValidator driverRepoValidator,
                DriverRepository driverRepository) {
        this.earphoneRepository = earphoneRepository;
        this.driverTypeRepository = driverTypeRepository;
        this.soundSignatureGrpcClient = soundSignatureGrpcClient;
        this.brandRepoValidator = brandRepoValidator;
        this.earphoneRepoValidator = earphoneRepoValidator;
        this.driverRepoValidator = driverRepoValidator;
        this.driverRepository = driverRepository;
    }

    public SignatureResponseDTO getSignature(String id){
        GetSignatureResponse response =
                soundSignatureGrpcClient.getSignature(id);

        var signature = response.getSignature();
        return SignatureMapper.toDTO(signature);
    }

    //get all earphones
    public List<EarphoneResponseDTO> getEarphones() {
        List<Earphone> earphones = earphoneRepository.findAll();

        return earphones.stream().map(EarphoneMapper::toDTO).toList();
    }

    public EarphoneResponseDTO getEarphone(Long id) {
        Earphone earphone=earphoneRepoValidator.findEarphoneById(id);
        return EarphoneMapper.toDTO(earphone);
    }

    //creating a new earphone
    public EarphoneResponseDTO createEarphone(EarphoneRequestDTO earphoneRequestDTO) {

        Brand brand= brandRepoValidator.validateBrand(earphoneRequestDTO);

        //lookup in the repository to ensure that the new brand and model does not already exist.
        earphoneRepoValidator.brandAndModelNotExist(brand, earphoneRequestDTO.getModel());

        //save the earphone to the repository
        Earphone earphone = EarphoneMapper.toModel(earphoneRequestDTO);
        earphone.setBrand(brand);
        earphone.setDrivers(checkEarphoneDrivers(earphone, earphoneRequestDTO));
        Earphone savedEarphone = earphoneRepository.save(earphone);

        return EarphoneMapper.toDTO(savedEarphone);
    }

    //updating existing earphone
    @Transactional
    public EarphoneResponseDTO updateEarphone(Long id, EarphoneRequestDTO earphoneRequestDTO) {

        //check if the given earphone id exists in the repository
        Earphone earphone = earphoneRepoValidator.findEarphoneById(id);

        Brand brand= brandRepoValidator.validateBrand(earphoneRequestDTO);

        //checks if the new brand and model exists in the repository
        earphoneRepoValidator.brandAndModelAndIdNotExist(brand, earphoneRequestDTO.getModel(), id);

        //set the new earphone variables
        earphone.setBrand(brand);
        earphone.setModel(earphoneRequestDTO.getModel());
        earphone.setMsrp(earphoneRequestDTO.getMsrp());
        earphone.setImageUrl(earphoneRequestDTO.getImageUrl());

        syncDrivers(earphone, earphoneRequestDTO);

        Earphone updatedEarphone = earphoneRepository.save(earphone);
        return EarphoneMapper.toDTO(updatedEarphone);
    }

    public SignatureResponseDTO updateEarphoneSignature(String id, SignatureRequestDTO signatureRequestDTO) {

        UpdateSignatureResponse response=soundSignatureGrpcClient.updateSignature(SignatureMapper.toSignature(id,signatureRequestDTO));

        return SignatureMapper.toDTO(response.getSignature());

    }

    //deleting existing earphone
    public void deleteEarphone(Long id) {
        earphoneRepository.delete(earphoneRepoValidator.findEarphoneById(id));
    }

    public List<Driver> checkEarphoneDrivers(Earphone earphone, EarphoneRequestDTO earphoneRequestDTO) {
        List<Driver> driverTypes = new ArrayList<>();

        if(earphoneRequestDTO.getDrivers()==null||
                earphoneRequestDTO.getDrivers().isEmpty()){
            throw new DriverFieldNullException("Driver field cannot be null");
        }

        Set<Long> incomingTypeIds = new HashSet<>();

        //validates every Earphone Driver DTO in the list
        for (EarphoneDriverRequestDTO driverDTO : earphoneRequestDTO.getDrivers()) {

            Driver driver = new Driver();
            Long id=driverDTO.getDriverTypeId();

            if (incomingTypeIds.contains(id)
            ) {
                throw new DriverTypeDuplicateException("Duplicate driver type in request: " + id);
            }else{
                incomingTypeIds.add(id);
            }

            if(driverRepository.existsByEarphoneIdAndDriverTypeId(earphone.getId(), id)){
                throw new DriverTypeDuplicateException("Duplicate driver type in request: " + id);
            }


            //add each validated driver to the list
            driver.setDriverType(driverRepoValidator.FindDriverTypeById(driverDTO.getDriverTypeId()));
            driver.setQuantity(driverDTO.getQuantity());

            driver.setEarphone(earphone);
            driverTypes.add(driver);
        }

        return driverTypes;
    }

    private void syncDrivers(Earphone earphone, EarphoneRequestDTO dto) {
        // Existing drivers keyed by driver type id
        Map<Long, Driver> existing = earphone.getDrivers().stream()
                .collect(Collectors.toMap(d -> d.getDriverType().getId(), d -> d));

        Set<Long> incomingTypeIds = new HashSet<>();

        if(dto.getDrivers()==null||
                dto.getDrivers().isEmpty()){
            throw new DriverFieldNullException("Driver field cannot be null");
        }

        for (EarphoneDriverRequestDTO driverDTO : dto.getDrivers()) {
            Long typeId = driverDTO.getDriverTypeId();


            if (incomingTypeIds.contains(typeId)
            ) {
                throw new DriverTypeDuplicateException("Duplicate driver type in request: " + typeId);
            }else{
                incomingTypeIds.add(typeId);
            }

            Driver driver = existing.get(typeId);
            if (driver != null) {
                // update in place
                driver.setQuantity(driverDTO.getQuantity());
            } else {
                // new driver type for this earphone
                Driver newDriver = new Driver();
                newDriver.setDriverType(driverRepoValidator.FindDriverTypeById(typeId));
                newDriver.setQuantity(driverDTO.getQuantity());
                newDriver.setEarphone(earphone);
                earphone.getDrivers().add(newDriver);
            }
        }

        // remove drivers whose type is no longer in the request (orphanRemoval deletes them)
        earphone.getDrivers().removeIf(d -> !incomingTypeIds.contains(d.getDriverType().getId()));
    }
}
