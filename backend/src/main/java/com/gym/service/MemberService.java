package com.gym.service;

import com.gym.common.PageVO;
import com.gym.dto.member.*;
import com.gym.entity.Member;

public interface MemberService {

    PageVO<Member> page(MemberQuery query);

    Member detail(Long id);

    Member createByAdmin(MemberCreateRequest req);

    Member updateByAdmin(Long id, MemberUpdateRequest req);

    void changeStatus(Long id, Integer status);

    /** 重置密码为给定值；不传则使用默认 "gym123456" */
    String resetPassword(Long id, String newPassword);

    void delete(Long id);

    Member myProfile();

    Member updateMyProfile(MemberProfileUpdateRequest req);

    void changeMyPassword(MemberPasswordChangeRequest req);
}
