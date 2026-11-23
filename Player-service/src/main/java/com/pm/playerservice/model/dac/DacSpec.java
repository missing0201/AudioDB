package com.pm.playerservice.model.dac;

import com.pm.playerservice.model.Player;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dac_spec")
@Getter @Setter
public class DacSpec {

    @Id
    private Long playerId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "player_id")
    private Player player;

    @OneToMany(mappedBy = "dacSpec", cascade = CascadeType.ALL,orphanRemoval = true)
    private List<DacChip> dacChips = new ArrayList<>();


    private Integer bitDepth;

    private boolean overSampling;
}
