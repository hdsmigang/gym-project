package com.gym.service;

import com.gym.common.PageVO;
import com.gym.dto.course.CourseCreateRequest;
import com.gym.dto.course.CourseQuery;
import com.gym.dto.course.CourseUpdateRequest;
import com.gym.entity.Course;

public interface CourseService {

    PageVO<Course> page(CourseQuery query);

    Course detail(Long id);

    Course create(CourseCreateRequest req);

    Course update(Long id, CourseUpdateRequest req);

    void changeStatus(Long id, String status);

    void delete(Long id);
}
