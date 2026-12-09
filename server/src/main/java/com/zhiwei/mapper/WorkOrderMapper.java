package com.zhiwei.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiwei.entity.WorkOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface WorkOrderMapper extends BaseMapper<WorkOrder> {

    @Update("UPDATE work_order SET status = #{to}, owner = #{owner}, version = version + 1 " +
            "WHERE id = #{id} AND status = #{from}")
    int casStatus(@Param("id") Long id,
                  @Param("from") String from,
                  @Param("to") String to,
                  @Param("owner") String owner);

    /**
     * SLA 超时升级：只有未升级过的工单才能更新，避免定时任务重复升级
     */
    @Update("UPDATE work_order SET priority = #{priority}, sla_escalated = 1, version = version + 1 " +
            "WHERE id = #{id} AND sla_escalated = 0")
    int escalateSla(@Param("id") Long id, @Param("priority") String priority);
}
