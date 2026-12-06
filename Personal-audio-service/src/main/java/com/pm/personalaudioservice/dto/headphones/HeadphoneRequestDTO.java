package com.pm.personalaudioservice.dto.headphones;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class HeadphoneRequestDTO {
    @NotNull
    private Long brandId;

    @NotBlank
    @Size(max=30,message = "Name cannot exceed 30 characters")
    private String model;

    @NotNull
    private BigDecimal msrp;

    // Optional; only our own media URLs (/api/media/<uuid>?size=...), so the catalogue can't link arbitrary sites
    @Size(max = 500)
    @Pattern(regexp = "^/api/media/[0-9a-fA-F-]{36}(\\?size=(thumb|medium|full))?$", message = "imageUrl must be a media-service URL")
    private String imageUrl;

    private List<HeadphoneDriverRequestDTO> drivers = new ArrayList<>();

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public BigDecimal getMsrp() {
        return msrp;
    }

    public void setMsrp(BigDecimal msrp) {
        this.msrp = msrp;
    }

    public List<HeadphoneDriverRequestDTO> getDrivers() {
        return drivers;
    }

    public void setDrivers(List<HeadphoneDriverRequestDTO> drivers) {
        this.drivers = drivers;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
