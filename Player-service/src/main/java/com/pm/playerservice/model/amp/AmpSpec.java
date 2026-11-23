package com.pm.playerservice.model.amp;

import com.pm.playerservice.model.Player;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class AmpSpec {

    @Id
    private Long playerId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "player_id")
    private Player player;

    private Double powerOutput;

    private Integer minImpedance;

    private Integer maxImpedance;

    @Enumerated(EnumType.STRING)
    private AmpClass ampClass;
}
