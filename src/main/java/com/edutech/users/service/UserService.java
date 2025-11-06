package com.edutech.users.service;

import com.edutech.users.dto.*;
import org.springframework.data.domain.Page;

public interface UserService {
    UserResponse getMe();
    UserResponse updateMe(UserMeUpdateRequest req);

    Page<UserResponse> search(UserFilter filter);
    UserResponse getById(Long id);
    UserResponse adminUpdate(Long id, AdminUserUpdateRequest req);
}
