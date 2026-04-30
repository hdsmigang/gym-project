package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course")
public class Course extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 教练 sys_user.id */
    private Long coachId;

    private String description;
    private Integer capacity;
    private Integer enrolled;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private BigDecimal price;
    /** OPEN / CLOSED / FINISHED */
    private String status;

    @TableField(exist = false)
    private String coachName;
}
