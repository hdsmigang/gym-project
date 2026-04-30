package com.gym.dto.staff;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "新建员工/管理员")
public class StaffCreateRequest {

    @NotBlank
    @Size(min = 3, max = 32)
    private String username;

    @NotBlank
    @Size(min = 6, max = 32)
    private String password;

    private String realName;

    @NotBlank
    @Pattern(regexp = "^(ADMIN|STAFF)$", message = "role 必须是 ADMIN 或 STAFF")
    @Schema(description = "ADMIN / STAFF", example = "STAFF")
    private String role;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
