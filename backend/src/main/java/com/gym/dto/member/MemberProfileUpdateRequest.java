package com.gym.dto.member;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "会员自助修改个人资料 (受限字段)")
public class MemberProfileUpdateRequest {

    private String realName;
    private Integer gender;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email
    private String email;

    private String avatar;
    private LocalDate birthday;
    private BigDecimal heightCm;
    private BigDecimal weightKg;
}
