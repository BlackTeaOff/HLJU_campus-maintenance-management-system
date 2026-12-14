package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class StatsService {

    private final JdbcTemplate jdbcTemplate;
    private final SysUserRepository sysUserRepository;

    public Map<String, Object> getOverviewStats() {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        if (!optUser.get().getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        Map<String, Object> summary = jdbcTemplate.queryForMap("""
                SELECT COUNT(*) AS totalOrders,
                       COALESCE(SUM(CASE WHEN status IN ('待审核', '待接单', '待重新派单', '维修中') THEN 1 ELSE 0 END), 0) AS pendingOrders,
                       COALESCE(SUM(CASE WHEN status IN ('待评价', '已完成') THEN 1 ELSE 0 END), 0) AS finishedOrders
                FROM repair_order
                """);

        List<Map<String, Object>> byCategory = jdbcTemplate.queryForList("""
                SELECT c.category_name AS name, COUNT(o.order_id) AS count
                FROM repair_category c
                LEFT JOIN repair_order o ON c.category_id = o.category_id
                GROUP BY c.category_id, c.category_name
                ORDER BY count DESC
                """);

        List<Map<String, Object>> byArea = jdbcTemplate.queryForList("""
                SELECT a.area_name AS name, COUNT(o.order_id) AS count
                FROM repair_area a
                LEFT JOIN repair_order o ON a.area_id = o.area_id
                GROUP BY a.area_id, a.area_name
                ORDER BY count DESC
                """);

        List<Map<String, Object>> byWorker = jdbcTemplate.queryForList("CALL sp_repairman_stats()");

        Map<String, Object> result = new HashMap<>();
        result.put("summary", summary);
        result.put("byCategory", byCategory);
        result.put("byArea", byArea);
        result.put("byWorker", byWorker);
        return result;
    }
}