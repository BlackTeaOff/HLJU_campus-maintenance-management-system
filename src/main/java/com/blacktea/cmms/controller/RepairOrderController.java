package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.dto.request.DispatchRequest;
import com.blacktea.cmms.dto.request.ReasonRequest;
import com.blacktea.cmms.dto.request.RepairFinishRequest;
import com.blacktea.cmms.dto.request.RepairSubmitRequest;
import com.blacktea.cmms.service.RepairOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/orders")
public class RepairOrderController {

    private final RepairOrderService repairOrderService;

    @PostMapping("/submit")
    public Result<Void> submitOrder(@RequestBody RepairSubmitRequest request) {
        repairOrderService.submitRepair(request);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyOrders() {
        return Result.success(repairOrderService.getMyOrders());
    }

    @PostMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Integer orderId) {
        repairOrderService.cancelOrder(orderId);
        return Result.success();
    }

    @PostMapping("/{orderId}/dispatch")
    public Result<Void> dispatchOrder(@PathVariable Integer orderId, @RequestBody DispatchRequest request) {
        repairOrderService.dispatchOrder(orderId, request);
        return Result.success();
    }

    @PostMapping("/{orderId}/reject")
    public Result<Void> rejectOrder(@PathVariable Integer orderId, @RequestBody ReasonRequest reason) {
        repairOrderService.rejectOrder(orderId, reason);
        return Result.success();
    }

    @PostMapping("/{orderId}/accept")
    public Result<Void> acceptOrder(@PathVariable Integer orderId) {
        repairOrderService.acceptOrder(orderId);
        return Result.success();
    }

    @PostMapping("/{orderId}/return")
    public Result<Void> returnOrder(@PathVariable Integer orderId, @RequestBody ReasonRequest reason) {
        repairOrderService.returnOrder(orderId, reason);
        return Result.success();
    }

    @PostMapping("/{orderId}/finish")
    public Result<Void> finishOrder(@PathVariable Integer orderId, @RequestBody RepairFinishRequest finishRequest) {
        repairOrderService.finishOrder(orderId, finishRequest);
        return Result.success();
    }

    @GetMapping("/export")
    public org.springframework.http.ResponseEntity<byte[]> exportCsv() {
        byte[] bytes = repairOrderService.exportOrdersCsv();
        return org.springframework.http.ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"repair_orders.csv\"")
                .contentType(org.springframework.http.MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(bytes);
    }
}
