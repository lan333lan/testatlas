package com.testatlas.auth;

import com.testatlas.auth.dto.LoginRequest;
import com.testatlas.auth.dto.LoginResponse;
import com.testatlas.auth.dto.UserView;
import com.testatlas.common.ApiException;
import com.testatlas.common.ApiResponse;
import com.testatlas.common.CurrentUser;
import com.testatlas.common.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    public AuthController(AuthService authService, UserMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;
    }

    @PostMapping("/auth/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me() {
        CurrentUser current = UserContext.current();
        User user = userMapper.findById(current.id());
        if (user == null) {
            throw new ApiException(404, "用户不存在");
        }
        return ApiResponse.ok(UserView.from(user));
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok(null);
    }
}
