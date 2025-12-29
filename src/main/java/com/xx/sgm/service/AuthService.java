package com.xx.sgm.service;

import com.xx.sgm.dto.AuthRequest;
import com.xx.sgm.dto.AuthResponse;

public interface AuthService {
    AuthResponse login(AuthRequest request);

    void register(AuthRequest request);
}
