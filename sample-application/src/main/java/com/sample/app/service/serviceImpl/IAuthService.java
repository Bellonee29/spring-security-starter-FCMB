package com.sample.app.service.serviceImpl;

import com.sample.app.dto.request.LoginRequest;
import com.security.core.model.AuthenticationResponse;

public interface IAuthService {
    AuthenticationResponse login(LoginRequest loginRequest);
}
