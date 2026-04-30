package com.gym.controller;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.dto.course.CourseQuery;
import com.gym.entity.Course;
import com.gym.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "21-课程浏览(任意已登录用户)")
@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @Operation(summary = "浏览课程 (默认仅展示 OPEN)")
    @GetMapping
    public Result<PageVO<Course>> list(CourseQuery q) {
        if (q.getStatus() == null || q.getStatus().isBlank()) {
            q.setStatus("OPEN");
        }
        return Result.success(courseService.page(q));
    }

    @Operation(summary = "课程详情")
    @GetMapping("/{id}")
    public Result<Course> detail(@PathVariable Long id) {
        return Result.success(courseService.detail(id));
    }
}
