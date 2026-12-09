package com.zhiwei.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("inspection_plan")
public class InspectionPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String cycle;
    private Integer progress;
    private String nextTime;
    private String owner;
    private Integer taskCount;
    private Integer doneCount;
}
