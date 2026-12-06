package com.pm.personalaudioservice.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "earphone",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"brand_id", "model"})
        }
)
@Getter
@Setter
public class Earphone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull
    @ManyToOne
    @JoinColumn(name="brand_id")
    private Brand brand;

    @NotNull
    private String model;

    @NotNull
    @PositiveOrZero
    private BigDecimal msrp;

    // Optional product photo (a public media-service URL)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @OneToMany(mappedBy = "earphone", cascade = CascadeType.ALL,orphanRemoval = true)
    @JsonManagedReference
    private List<Driver> drivers = new ArrayList<>();
}
