package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.dto.request.AreaRequest;
import com.blacktea.cmms.entity.RepairArea;
import com.blacktea.cmms.service.RepairAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/add")
    public Result<Void> addArea(@RequestBody AreaRequest area) {
        repairAreaService.addArea(area);
        return Result.success();
    }

    @PostMapping("/{areaId}/update")
    public Result<Void> updateArea(@PathVariable Integer areaId, @RequestBody AreaRequest area) {
        repairAreaService.updateArea(areaId, area);
        return Result.success();
    }

    @DeleteMapping("/{areaId}/delete")
    public Result<Void> deleteArea(@PathVariable Integer areaId) {
        repairAreaService.deleteArea(areaId);
        return Result.success();
    }
}
