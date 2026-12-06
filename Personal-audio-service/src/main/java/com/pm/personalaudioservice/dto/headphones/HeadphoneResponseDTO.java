package com.pm.personalaudioservice.dto.headphones;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class HeadphoneResponseDTO {
    private long id;
    private Long brandId;
    private String brand;
    private String model;
    private BigDecimal msrp;
    private String imageUrl;

    private List<HeadphoneDriverResponseDTO> drivers = new ArrayList<>();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<HeadphoneDriverResponseDTO> getDrivers() {
        return drivers;
    }

    public void setDrivers(List<HeadphoneDriverResponseDTO> drivers) {
        this.drivers = drivers;
    }
}
