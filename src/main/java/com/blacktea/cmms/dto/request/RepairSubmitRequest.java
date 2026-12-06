package com.blacktea.cmms.dto.request;

public record RepairSubmitRequest(Integer categoryId, Integer areaId, String description,
                                  String contactPhone, String image, String locationDetail) {
}