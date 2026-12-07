package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.dto.request.EvaluationRequest;
import com.blacktea.cmms.entity.Evaluation;
import com.blacktea.cmms.entity.RepairOrder;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.EvaluationRepository;
import com.blacktea.cmms.repository.RepairOrderRepository;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final SysUserRepository sysUserRepository;
    private final RepairOrderRepository repairOrderRepository;

    @Transactional
    public void submitEvaluation(EvaluationRequest evaluation) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("报修人")) throw new BusinessException("拒绝访问");

        if (evaluation.orderId() == null) throw new BusinessException("工单号不能为空");

        Optional<RepairOrder> optOrder = repairOrderRepository.findById(evaluation.orderId());
        if (optOrder.isEmpty()) throw new BusinessException("工单不存在");
        RepairOrder order = optOrder.get();

        if (!user.getUserId().equals(order.getReporterId())) throw new BusinessException("拒绝访问");

        if (!order.getStatus().equals("待评价")) throw new BusinessException("状态不为待评价, 无法评价");

        if (evaluation.score() == null || evaluation.score() < 1 || evaluation.score() > 5) {
            throw new BusinessException("评分必须在 1-5 之间");
        }

        // order 的状态改变在数据库触发器里

        Evaluation eva = new Evaluation();
        eva.setUserId(user.getUserId());
        eva.setOrderId(order.getOrderId());
        eva.setScore(evaluation.score());
        eva.setComment(evaluation.comment());

        evaluationRepository.save(eva);
    }
}
