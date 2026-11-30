package com.blacktea.cmms.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "repair_area")
public class RepairArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer areaId;

    @Column(name = "area_name")
    private String areaName;
}
