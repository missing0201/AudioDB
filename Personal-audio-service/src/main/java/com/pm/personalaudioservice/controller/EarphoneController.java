package com.pm.personalaudioservice.controller;

import com.pm.personalaudioservice.dto.earphones.EarphoneRequestDTO;
import com.pm.personalaudioservice.dto.earphones.EarphoneResponseDTO;
import com.pm.personalaudioservice.dto.Signature.SignatureRequestDTO;
import com.pm.personalaudioservice.dto.Signature.SignatureResponseDTO;
import com.pm.personalaudioservice.service.EarphoneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/iem")
@Tag(name="Earphone",description = "API for managing earphones")
public class EarphoneController {
    private final EarphoneService earphoneService;

    public EarphoneController(EarphoneService earphoneService) {
        this.earphoneService = earphoneService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('read:earphones')")
    @Operation(summary = "Get all earphones")
    public ResponseEntity<List<EarphoneResponseDTO>> getEarphones() {
        List<EarphoneResponseDTO> earphones = earphoneService.getEarphones();
        return ResponseEntity.ok().body(earphones);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('read:earphones')")
    @Operation(summary = "Get earphone by id")
    public ResponseEntity<EarphoneResponseDTO> getEarphone(@PathVariable Long id) {
        EarphoneResponseDTO earphoneResponseDTO = earphoneService.getEarphone(id);
        return ResponseEntity.ok().body(earphoneResponseDTO);
    }

    @GetMapping("/{id}/signature")
    @PreAuthorize("hasAuthority('read:signatures')")
    @Operation(summary = "Get an earphone's signature")
    public ResponseEntity<SignatureResponseDTO> getEarphoneSignature(
            @PathVariable String id) {

        return ResponseEntity.ok(earphoneService.getSignature(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('create:earphones')")
    @Operation(summary = "Create a new earphone")
    public ResponseEntity<EarphoneResponseDTO> createEarphone(@Valid @RequestBody EarphoneRequestDTO earphoneRequestDTO) {
        EarphoneResponseDTO earphoneResponseDTO = earphoneService.createEarphone(earphoneRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(earphoneResponseDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('update:earphones')")
    @Operation(summary = "Update an earphone by ID")
    public ResponseEntity<EarphoneResponseDTO> updateEarphone(@PathVariable Long id,
                                                              @Valid @RequestBody EarphoneRequestDTO earphoneRequestDTO) {
        EarphoneResponseDTO earphoneResponseDTO = earphoneService.updateEarphone(id, earphoneRequestDTO);

        return ResponseEntity.ok().body(earphoneResponseDTO);
    }

    @PutMapping("/{id}/signature")
    @PreAuthorize("hasAuthority('update:signatures')")
    @Operation(summary = "Update an earphone's signature")
    public ResponseEntity<SignatureResponseDTO> updateEarphoneSignature(@PathVariable String id,
            @Valid @RequestBody SignatureRequestDTO signatureRequestDTO) {

        return ResponseEntity.ok(earphoneService.updateEarphoneSignature(id,signatureRequestDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('delete:earphones')")
    @Operation(summary = "Delete an earphone by ID")
    public ResponseEntity<Void> deleteEarphone(@PathVariable Long id) {
        earphoneService.deleteEarphone(id);
        return ResponseEntity.noContent().build();
    }
}
