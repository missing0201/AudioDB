package com.pm.playerservice.model;

import com.pm.playerservice.model.amp.AmpSpec;
import com.pm.playerservice.model.dac.DacSpec;
import jakarta.persistence.*;
import jakarta.validation.Constraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(uniqueConstraints ={
        @UniqueConstraint(columnNames= {"brand_id","model"})
        })
@Getter
@Setter
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(nullable = false)
    private String model;

    // Optional product photo (a public media-service URL)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlayerType playerType;

    @OneToOne(
            mappedBy = "player",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private DacSpec dacSpec;

    @OneToOne(
            mappedBy = "player",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )

    private AmpSpec ampSpec;

    @PrePersist
    @PreUpdate
    public void syncAndValidateType() {
        boolean dac = dacSpec != null;
        boolean amp = ampSpec != null;
        if (!dac && !amp) throw new IllegalStateException("Player needs at least one spec");
        this.playerType = dac && amp ? PlayerType.DAC_AMP
                : dac ? PlayerType.DAC
                  : PlayerType.AMP;
    }

    public void setDacSpec(DacSpec dacSpec) {
        this.dacSpec = dacSpec;
        if (dacSpec != null) dacSpec.setPlayer(this);
    }

    public void setAmpSpec(AmpSpec ampSpec) {
        this.ampSpec = ampSpec;
        if (ampSpec != null) ampSpec.setPlayer(this);
    }
}
