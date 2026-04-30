package com.gym.service;

import com.gym.common.PageVO;
import com.gym.dto.staff.StaffCreateRequest;
import com.gym.dto.staff.StaffQuery;
import com.gym.dto.staff.StaffUpdateRequest;
import com.gym.entity.SysUser;

public interface StaffService {

    PageVO<SysUser> page(StaffQuery query);

    SysUser detail(Long id);

    SysUser create(StaffCreateRequest req);

    SysUser update(Long id, StaffUpdateRequest req);

    void changeStatus(Long id, Integer status);

    String resetPassword(Long id, String newPassword);

    void delete(Long id);
}
