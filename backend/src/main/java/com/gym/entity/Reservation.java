package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("reservation")
public class Reservation extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;
    private LocalDate reserveDate;
    private String timeSlot;
    /** BOOKED / CANCELLED / USED */
    private String status;
    private String remark;

    @TableField(exist = false)
    private String memberName;
}
