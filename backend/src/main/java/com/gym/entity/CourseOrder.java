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
@TableName("course_order")
public class CourseOrder extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long memberId;
    private Long courseId;
    private BigDecimal amount;
    /** PAID / CANCELLED / REFUNDED */
    private String status;
    private LocalDateTime payTime;

    @TableField(exist = false)
    private String memberName;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private LocalDateTime courseStartTime;
}
