package com.gym.service;

import com.gym.dto.auth.LoginRequest;
import com.gym.dto.auth.LoginResponse;
import com.gym.dto.auth.RegisterMemberRequest;

public interface AuthService {

    LoginResponse adminLogin(LoginRequest req);

    LoginResponse memberLogin(LoginRequest req);

    LoginResponse memberRegister(RegisterMemberRequest req);
}
