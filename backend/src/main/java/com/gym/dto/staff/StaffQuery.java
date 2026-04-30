package com.gym.dto.staff;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "员工分页查询条件")
public class StaffQuery {

    private long page = 1;
    private long size = 10;

    @Schema(description = "关键字 (匹配 username/realName/phone)")
    private String keyword;

    @Schema(description = "角色: ADMIN / STAFF")
    private String role;

    @Schema(description = "状态: 1=启用, 0=禁用")
    private Integer status;
}
