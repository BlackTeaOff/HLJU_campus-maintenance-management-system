package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.entity.RepairArea;
import com.blacktea.cmms.service.RepairAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/areas")
public class RepairAreaController {

    private final RepairAreaService repairAreaService;

    @GetMapping("/all")
    public Result<List<RepairArea>> getAllAreas() {
        return Result.success(repairAreaService.getAllArea());
    }
}
