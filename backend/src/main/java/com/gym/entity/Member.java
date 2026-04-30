package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member")
public class Member extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    @JsonIgnore
    private String password;

    private String realName;
    /** 1=男 2=女 */
    private Integer gender;
    private String phone;
    private String email;
    private String avatar;
    private LocalDate birthday;
    private BigDecimal heightCm;
    private BigDecimal weightKg;
    private String membership;
    private LocalDate expireDate;
    private Integer status;
}
