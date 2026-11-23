package com.pm.playerservice.model.dac;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"dac_spec_id","model_id"})})
@Getter @Setter
public class DacChip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dac_spec_id",nullable = false)
    private DacSpec dacSpec;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id",nullable = false)
    private DacChipModel model;

    private int quantity;
}
