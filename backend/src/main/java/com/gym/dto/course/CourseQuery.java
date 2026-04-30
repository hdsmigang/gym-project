package com.gym.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "课程分页查询")
public class CourseQuery {

    private long page = 1;
    private long size = 10;

    @Schema(description = "名称模糊匹配")
    private String name;

    @Schema(description = "教练 sys_user.id")
    private Long coachId;

    @Schema(description = "OPEN / CLOSED / FINISHED")
    private String status;

    @Schema(description = "起始时间下限 (>=)")
    private LocalDateTime startFrom;

    @Schema(description = "起始时间上限 (<)")
    private LocalDateTime startTo;
}
