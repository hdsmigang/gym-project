package com.gym.controller.admin;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.dto.course.CourseCreateRequest;
import com.gym.dto.course.CourseQuery;
import com.gym.dto.course.CourseStatusRequest;
import com.gym.dto.course.CourseUpdateRequest;
import com.gym.entity.Course;
import com.gym.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "20-课程管理(管理端)")
@RestController
@RequestMapping("/admin/courses")
@RequiredArgsConstructor
public class AdminCourseController {

    private final CourseService courseService;

    @Operation(summary = "课程分页查询")
    @GetMapping
    public Result<PageVO<Course>> page(CourseQuery q) {
        return Result.success(courseService.page(q));
    }

    @Operation(summary = "课程详情")
    @GetMapping("/{id}")
    public Result<Course> detail(@PathVariable Long id) {
        return Result.success(courseService.detail(id));
    }

    @Operation(summary = "新建课程")
    @PostMapping
    public Result<Course> create(@Valid @RequestBody CourseCreateRequest req) {
        return Result.success(courseService.create(req));
    }

    @Operation(summary = "编辑课程")
    @PutMapping("/{id}")
    public Result<Course> update(@PathVariable Long id, @Valid @RequestBody CourseUpdateRequest req) {
        return Result.success(courseService.update(id, req));
    }

    @Operation(summary = "切换课程状态 (OPEN/CLOSED/FINISHED)")
    @PatchMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @Valid @RequestBody CourseStatusRequest req) {
        courseService.changeStatus(id, req.getStatus());
        return Result.success();
    }

    @Operation(summary = "删除课程 (逻辑)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.success();
    }
}
