package com.edutech.users.service;

import com.edutech.common.api.StdError;
import com.edutech.common.exception.AppException;
import com.edutech.users.UserMapper;
import com.edutech.users.dto.*;
import com.edutech.users.entity.User;
import com.edutech.users.enums.Gender;
import com.edutech.users.repository.UserRepository;
import com.edutech.users.repository.UserSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;

    private String currentEmail() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null ? null : a.getName();
    }

    private User currentUser() {
        return userRepo.findByEmail(currentEmail())
                .orElseThrow(() -> new AppException(StdError.NOT_FOUND, "User not found"));
    }

    @Override
    public UserResponse getMe() {
        return UserMapper.toDto(currentUser());
    }

    @Override
    public UserResponse updateMe(UserMeUpdateRequest req) {
        User u = currentUser();

        if (req.getFullName() != null)  u.setFullName(req.getFullName().trim());
        if (req.getPhone() != null)     u.setPhone(req.getPhone().trim());
        if (req.getAvatarUrl() != null) u.setAvatarUrl(req.getAvatarUrl().trim());

        // gender lưu dạng String (MALE/FEMALE/OTHER)
        if (req.getGender() != null) {
            String g = req.getGender().trim();
            if (!g.isBlank()) {
                try {
                    // nếu bạn muốn chuẩn hóa theo enum tự định nghĩa
                    Gender parsed = Gender.valueOf(g.toUpperCase());
                    u.setGender(parsed.name());
                } catch (IllegalArgumentException e) {
                    // không ép buộc, chấp nhận string client gửi
                    u.setGender(g);
                }
            }
        }

        if (req.getDateOfBirth() != null) u.setDateOfBirth(req.getDateOfBirth());
        userRepo.save(u);
        return UserMapper.toDto(u);
    }

    // ---------- ADMIN ----------
    @Override
    public Page<UserResponse> search(UserFilter filter) {
        int page = filter.getPage() == null ? 0 : Math.max(filter.getPage(), 0);
        int size = filter.getSize() == null ? 20 : Math.min(filter.getSize(), 100);

        Sort sort = Sort.by("createdAt").descending();
        if (filter.getSort() != null && !filter.getSort().isBlank()) {
            String[] parts = filter.getSort().split(",");
            String prop = parts[0].trim();
            Sort.Direction dir = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim()))
                    ? Sort.Direction.ASC : Sort.Direction.DESC;
            sort = Sort.by(dir, prop);
        }

        Specification<User> spec = Specification.allOf(
                UserSpecs.keyword(filter.getKeyword()),
                UserSpecs.role(filter.getRole()),
                UserSpecs.status(filter.getStatus())
        );

        Pageable pageable = PageRequest.of(page, size, sort);
        return userRepo.findAll(spec, pageable)
                .map(UserMapper::toDto);
    }

    @Override
    public UserResponse getById(Long id) {
        var u = userRepo.findById(id)
                .orElseThrow(() -> new AppException(StdError.NOT_FOUND, "User not found"));
        return UserMapper.toDto(u);
    }

    @Override
    public UserResponse adminUpdate(Long id, AdminUserUpdateRequest req) {
        var u = userRepo.findById(id)
                .orElseThrow(() -> new AppException(StdError.NOT_FOUND, "User not found"));

        if (req.getFullName() != null)  u.setFullName(req.getFullName().trim());
        if (req.getPhone() != null)     u.setPhone(req.getPhone().trim());
        if (req.getAvatarUrl() != null) u.setAvatarUrl(req.getAvatarUrl().trim());

        // gender String
        if (req.getGender() != null) {
            String g = req.getGender().trim();
            if (!g.isBlank()) {
                try {
                    Gender parsed = Gender.valueOf(g.toUpperCase());
                    u.setGender(parsed.name());
                } catch (IllegalArgumentException e) {
                    u.setGender(g);
                }
            }
        }

        if (req.getRole() != null)      u.setRole(req.getRole());
        if (req.getStatus() != null)    u.setStatus(req.getStatus());

        userRepo.save(u);
        return UserMapper.toDto(u);
    }
}
