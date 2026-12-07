package com.blacktea.cmms.dto.request;

public record EvaluationRequest(Integer orderId, Integer score, String comment) {
}
