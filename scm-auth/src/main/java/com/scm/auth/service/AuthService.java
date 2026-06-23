package com.scm.auth.service;

import com.scm.auth.dto.LoginRequest;
import com.scm.common.result.Result;

public interface AuthService {
    Result<?> login(LoginRequest request);
    Result<?> refresh(String token);
}
