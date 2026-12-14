package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.dto.request.DispatchRequest;
import com.blacktea.cmms.dto.request.ReasonRequest;
import com.blacktea.cmms.dto.request.RepairFinishRequest;
import com.blacktea.cmms.dto.request.RepairSubmitRequest;
import com.blacktea.cmms.entity.RepairOrder;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.RepairAreaRepository;
import com.blacktea.cmms.repository.RepairCategoryRepository;
import com.blacktea.cmms.repository.RepairOrderRepository;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@RequiredArgsConstructor
@Service
public class RepairOrderService {

    private final RepairOrderRepository repairOrderRepository;
    private final SysUserRepository sysUserRepository;
    private final RepairAreaRepository repairAreaRepository;
    private final RepairCategoryRepository repairCategoryRepository;

    // 事务注解, 失败则会回滚
    @Transactional
    public void submitRepair(RepairSubmitRequest request) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();
        if (!user.getRole().equals("报修人")) throw new BusinessException("拒绝访问");

        if (request.areaId() == null) throw new BusinessException("区域不能为空");
        if (!repairAreaRepository.existsById(request.areaId())) throw new BusinessException("区域不存在");

        if (request.categoryId() == null) throw new BusinessException("分类不能为空");
        if (!repairCategoryRepository.existsById(request.categoryId())) throw new BusinessException("分类不存在");

        if (request.description() == null || request.description().isBlank()) throw new BusinessException("描述不能为空");

        if (request.contactPhone() == null || request.contactPhone().isBlank())
            throw new BusinessException("联系方式不能为空");
        if (request.contactPhone().length() != 11) throw new BusinessException("手机号必须为 11 位");
        for (int i = 0; i < request.contactPhone().length(); i++) {
            if (request.contactPhone().charAt(i) < '0' || request.contactPhone().charAt(i) > '9') {
                throw new BusinessException("联系方式必须为纯数字");
            }
        }

        if (request.locationDetail() == null || request.locationDetail().isBlank())
            throw new BusinessException("详细位置不能为空");

        RepairOrder order = new RepairOrder();
        order.setReporterId(user.getUserId());
        order.setAreaId(request.areaId());
        order.setCategoryId(request.categoryId());
        order.setDescription(request.description());
        order.setContactPhone(request.contactPhone());
        order.setLocationDetail(request.locationDetail());
        order.setImage(request.image());

        repairOrderRepository.save(order);
    }

    @Transactional
    public void cancelOrder(Integer orderId) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();

        if (!user.getRole().equals("报修人")) throw new BusinessException("拒绝访问");

        Optional<RepairOrder> optOrder = repairOrderRepository.findById(orderId);
        if (optOrder.isEmpty()) {
            throw new BusinessException("工单不存在");
        }
        RepairOrder order = optOrder.get();

        if (!Objects.equals(order.getReporterId(), user.getUserId())) {
            throw new BusinessException("拒绝访问");
        }

        if (!order.getStatus().equals("待审核") && !order.getStatus().equals("待重新派单") &&
                !order.getStatus().equals("待接单")) {
            throw new BusinessException("工单状态不为待审核, 待重新派单或待接单, 无法取消");
        }

        order.setStatus("已取消");
    }

    List<String> allStatus = new ArrayList<>(List.of("待审核", "待接单", "待重新派单", "维修中",
            "待评价", "已完成", "已取消", "已驳回"));

    // 根据用户的 role 返回各自所需工单
    public List<Map<String, Object>> getMyOrders() {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();

        if (user.getRole().equals("报修人")) {
            return repairOrderRepository.findOrdersWithDetail(user.getUserId(), null, allStatus);
        }
        if (user.getRole().equals("维修人员")) {
            return repairOrderRepository.findOrdersWithDetail(null, user.getUserId(), allStatus);
        } else {
            return repairOrderRepository.findOrdersWithDetail(null, null, allStatus);
        }
    }

    @Transactional
    public void dispatchOrder(Integer orderId, DispatchRequest request) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        Optional<RepairOrder> optOrder = repairOrderRepository.findById(orderId);
        if (optOrder.isEmpty()) throw new BusinessException("工单不存在");
        RepairOrder order = optOrder.get();

        if (!order.getStatus().equals("待审核") && !order.getStatus().equals("待重新派单")) {
            throw new BusinessException("工单状态不为待审核或待重新派单, 无法派单");
        }

        if (request.repairmanId() == null) throw new BusinessException("维修人员 ID 不能为空");

        Optional<SysUser> optRepairman = sysUserRepository.findById(request.repairmanId());
        if (optRepairman.isEmpty()) throw new BusinessException("维修人员不存在");
        SysUser repairman = optRepairman.get();

        if (!repairman.getRole().equals("维修人员")) throw new BusinessException("该用户不为维修人员");

        order.setRepairmanId(request.repairmanId());
        order.setStatus("待接单");
        order.setDispatchTime(LocalDateTime.now());
    }

    @Transactional
    public void rejectOrder(Integer orderId, ReasonRequest reason) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        Optional<RepairOrder> optOrder = repairOrderRepository.findById(orderId);
        if (optOrder.isEmpty()) throw new BusinessException("工单不存在");
        RepairOrder order = optOrder.get();

        if (!order.getStatus().equals("待审核")) throw new BusinessException("工单状态不为待审核, 无法驳回");

        if (reason.reason() == null || reason.reason().isBlank()) throw new BusinessException("驳回原因不能为空");

        order.setStatus("已驳回");
        order.setRejectReason(reason.reason());
    }

    @Transactional
    public void acceptOrder(Integer orderId) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();

        if (!user.getRole().equals("维修人员")) throw new BusinessException("拒绝访问");

        Optional<RepairOrder> optOrder = repairOrderRepository.findById(orderId);
        if (optOrder.isEmpty()) throw new BusinessException("工单不存在");
        RepairOrder order = optOrder.get();

        if (!user.getUserId().equals(order.getRepairmanId())) throw new BusinessException("拒绝访问");

        if (!order.getStatus().equals("待接单")) throw new BusinessException("状态不为待接单, 无法接单");

        order.setStatus("维修中");
        order.setAcceptTime(LocalDateTime.now());
    }

    @Transactional
    public void returnOrder(Integer orderId, ReasonRequest reason) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();

        if (!user.getRole().equals("维修人员")) throw new BusinessException("拒绝访问");

        Optional<RepairOrder> optOrder = repairOrderRepository.findById(orderId);
        if (optOrder.isEmpty()) throw new BusinessException("工单不存在");
        RepairOrder order = optOrder.get();

        if (!user.getUserId().equals(order.getRepairmanId())) throw new BusinessException("拒绝访问");

        if (!order.getStatus().equals("待接单")) throw new BusinessException("状态不为待接单, 无法回退");

        if (reason.reason() == null || reason.reason().isBlank()) throw new BusinessException("回退原因不能为空");

        order.setRepairmanId(null);
        order.setStatus("待重新派单");
        order.setRejectReason(reason.reason());
    }

    @Transactional
    public void finishOrder(Integer orderId, RepairFinishRequest finishRequest) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        SysUser user = optUser.get();

        if (!user.getRole().equals("维修人员")) throw new BusinessException("拒绝访问");

        Optional<RepairOrder> optOrder = repairOrderRepository.findById(orderId);
        if (optOrder.isEmpty()) throw new BusinessException("工单不存在");
        RepairOrder order = optOrder.get();

        if (!user.getUserId().equals(order.getRepairmanId())) throw new BusinessException("拒绝访问");

        if (!order.getStatus().equals("维修中")) throw new BusinessException("状态不为维修中, 无法提交");

        if (finishRequest.repairResult() == null || finishRequest.repairResult().isBlank()) {
            throw new BusinessException("维修结果说明不能为空");
        }

        order.setRepairResult(finishRequest.repairResult());
        order.setRepairImage(finishRequest.repairImage());
        order.setRepairFinishTime(LocalDateTime.now());
        order.setStatus("待评价");
    }

    public byte[] exportOrdersCsv() {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        if (!optUser.get().getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        List<Map<String, Object>> orders = repairOrderRepository.findOrdersWithDetail(null, null, allStatus);

        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("工单号,报修人,报修分类,维修区域,详细位置,联系电话,故障描述,当前状态,维修人员,报修时间,维修完成时间,评价星级,评价内容\n");

        for (Map<String, Object> o : orders) {
            sb.append(csvCell(o.get("order_id"))).append(',')
                    .append(csvCell(o.get("reporter_name"))).append(',')
                    .append(csvCell(o.get("category_name"))).append(',')
                    .append(csvCell(o.get("area_name"))).append(',')
                    .append(csvCell(o.get("location_detail"))).append(',')
                    .append(csvCell(o.get("contact_phone"))).append(',')
                    .append(csvCell(o.get("description"))).append(',')
                    .append(csvCell(o.get("status"))).append(',')
                    .append(csvCell(o.get("repairman_name"))).append(',')
                    .append(csvCell(o.get("report_time"))).append(',')
                    .append(csvCell(o.get("repair_finish_time"))).append(',')
                    .append(csvCell(o.get("score"))).append(',')
                    .append(csvCell(o.get("comment"))).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String csvCell(Object val) {
        if (val == null) return "";
        String s = val.toString().replace("\"", "\"\"");
        return "\"" + s + "\"";
    }
}
