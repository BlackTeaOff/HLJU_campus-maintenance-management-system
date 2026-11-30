package com.blacktea.cmms.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "repair_order")
public class RepairOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Integer orderId;

    @Column(name = "reporter_id")
    private Integer reporterId;

    @Column(name = "repairman_id")
    private Integer repairmanId;

    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "area_id")
    private Integer areaId;

    @Column(name = "report_time")
    private LocalDateTime reportTime = LocalDateTime.now();

    @Column(name = "description")
    private String description;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "image")
    private String image;

    @Column(name = "location_detail")
    private String locationDetail;

    @Column(name = "status")
    private String status = "待审核";

    @Column(name = "dispatch_time")
    private LocalDateTime dispatchTime;

    @Column(name = "accept_time")
    private LocalDateTime acceptTime;

    @Column(name = "repair_finish_time")
    private LocalDateTime repairFinishTime;

    @Column(name = "repair_result")
    private String repairResult;

    @Column(name = "repair_image")
    private String repairImage;

    @Column(name = "reject_reason")
    private String rejectReason;
}
