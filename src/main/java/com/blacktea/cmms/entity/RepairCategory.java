package com.blacktea.cmms.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "repair_category")
public class RepairCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "category_name")
    private String categoryName;
}
