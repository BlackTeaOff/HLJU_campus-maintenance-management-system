package com.blacktea.cmms.repository;

import com.blacktea.cmms.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EvaluationRepository extends JpaRepository<Evaluation, Integer> {

    // 判断某个工单表有没有被评价, 防止重复评价
    boolean existsByOrderId(Integer orderId);

    // 查询一个工单的评价
    Optional<Evaluation> findByOrderId(Integer orderId);
}
