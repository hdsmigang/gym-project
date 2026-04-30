package com.gym.dto.staff;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "编辑员工")
public class StaffUpdateRequest {

    private String realName;

    @Pattern(regexp = "^$|^(ADMIN|STAFF)$", message = "role 必须是 ADMIN 或 STAFF")
    private String role;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
