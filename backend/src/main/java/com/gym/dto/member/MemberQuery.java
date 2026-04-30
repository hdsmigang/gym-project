package com.gym.dto.member;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "会员分页查询条件")
public class MemberQuery {

    @Schema(description = "页码 (从 1 开始)", example = "1")
    private long page = 1;

    @Schema(description = "每页大小", example = "10")
    private long size = 10;

    @Schema(description = "关键字 (匹配 username/realName/phone)")
    private String keyword;

    @Schema(description = "状态: 1=启用, 0=禁用")
    private Integer status;

    @Schema(description = "会员等级")
    private String membership;
}
