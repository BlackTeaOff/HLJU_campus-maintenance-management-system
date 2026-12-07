package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.dto.request.EvaluationRequest;
import com.blacktea.cmms.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/evaluations")
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping("/submit")
    public Result<Void> submitEvaluation(@RequestBody EvaluationRequest evaluation) {
        evaluationService.submitEvaluation(evaluation);
        return Result.success();
    }
}
