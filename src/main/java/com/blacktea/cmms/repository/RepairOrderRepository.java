package com.blacktea.cmms.repository;

import com.blacktea.cmms.entity.RepairOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, Integer> {

    /*
    // 通过报修人 ID 找到对应报修单, 按报修时间降序排序 (报修人查询报修进度用的上)
    List<RepairOrder> findByReporterIdOrderByReportTimeDesc(Integer reporterId);

    // 通过维修人员 ID 找到对应报修单 (维修人员查看工单列表用的上)
    List<RepairOrder> findByRepairmanIdOrderByReportTimeDesc(Integer repairmanId);

    // 通过工单状态找报修单 (管理员查看待审核与待重新派单的工单)
    List<RepairOrder> findByStatusInOrderByReportTimeDesc(List<String> statuses);
    */

    // 一个 Map 代表一行数据, 里面有多个键值对, String 是属性名, Object 是属性本身
    // List 就是多个 Map, 也就是多行数据的集合
    // : 代表使用传入的参数
    // 如果 IS NULL 为真就跳过这个条件
    // Service 里确保 status 不为空, 如果为空就传所有 status
    @Query(value = """
        SELECT o.*,
               c.category_name AS category_name,
               a.area_name     AS area_name,
               u1.name         AS reporter_name,
               u2.name         AS repairman_name,
               e.score         AS score,
               e.comment       AS comment,
               e.evaluate_time AS evaluate_time
        FROM repair_order o
                 LEFT JOIN repair_category c ON o.category_id = c.category_id
                 LEFT JOIN repair_area a ON o.area_id = a.area_id
                 LEFT JOIN sys_user u1 ON o.reporter_id = u1.user_id
                 LEFT JOIN sys_user u2 ON o.repairman_id = u2.user_id
                 LEFT JOIN evaluation e ON o.order_id = e.order_id
        WHERE (:reporterId IS NULL OR o.reporter_id = :reporterId)
          AND (:repairmanId IS NULL OR o.repairman_id = :repairmanId)
          AND (o.status IN (:status))
        ORDER BY o.report_time DESC
""", nativeQuery = true)
    List<Map<String, Object>> findOrdersWithDetail(@Param("reporterId") Integer reporterId,
                                                   @Param("repairmanId") Integer repairmanId,
                                                   @Param("status") List<String> statuses);


}
