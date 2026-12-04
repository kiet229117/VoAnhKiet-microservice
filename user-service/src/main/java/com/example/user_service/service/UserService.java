package com.example.user_service.service;

import com.example.user_service.dto.LoginRequest;
import com.example.user_service.dto.StatusUpdateRequest;
import com.example.user_service.dto.UserRequest;
import com.example.user_service.dto.UserResponse;
import com.example.user_service.entity.User;
import com.example.user_service.exception.ResourceNotFoundException;
import com.example.user_service.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void initSeedData() {
        try {
            if (userRepository.count() == 0) {
                userRepository.save(new User("manager01", "Lê Hoàng Nam", "WAREHOUSE_MANAGER", "nam.le@warehouse.vn", "KHO-A", "ACTIVE"));
                userRepository.save(new User("keeper01", "Nguyễn Văn A", "WAREHOUSE_KEEPER", "a.nguyen@warehouse.vn", "KHO-A", "ACTIVE"));
                userRepository.save(new User("keeper02", "Trần Thị B", "WAREHOUSE_KEEPER", "b.tran@warehouse.vn", "KHO-B", "ACTIVE"));
                userRepository.save(new User("purchasing01", "Phạm Minh Tuấn", "PURCHASING_STAFF", "tuan.pham@warehouse.vn", "ALL", "ACTIVE"));
            }
        } catch (Exception ignored) {
        }
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(
                u.getId(),
                u.getUsername(),
                u.getFullName(),
                u.getRole(),
                u.getEmail(),
                u.getWarehouse(),
                u.getStatus()
        );
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse getById(Integer id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + id));
        return toResponse(u);
    }

    public UserResponse create(UserRequest request) {
        User newUser = new User(
                request.username().trim(),
                request.fullName().trim(),
                request.role().trim().toUpperCase(),
                (request.email() != null && !request.email().isBlank()) ? request.email().trim() : request.username().trim() + "@warehouse.vn",
                (request.warehouse() != null && !request.warehouse().isBlank()) ? request.warehouse().trim() : "KHO-A",
                (request.status() != null && !request.status().isBlank()) ? request.status().trim().toUpperCase() : "ACTIVE"
        );
        return toResponse(userRepository.save(newUser));
    }

    public UserResponse update(Integer id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + id));

        user.setUsername(request.username().trim());
        user.setFullName(request.fullName().trim());
        user.setRole(request.role().trim().toUpperCase());
        if (request.email() != null && !request.email().isBlank()) user.setEmail(request.email().trim());
        if (request.warehouse() != null && !request.warehouse().isBlank()) user.setWarehouse(request.warehouse().trim());
        if (request.status() != null && !request.status().isBlank()) user.setStatus(request.status().trim().toUpperCase());

        return toResponse(userRepository.save(user));
    }

    public void delete(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy nhân viên: " + id);
        }
        userRepository.deleteById(id);
    }

    public List<UserResponse> getUsersByRole(String role) {
        return userRepository.findByRoleIgnoreCase(role).stream().map(this::toResponse).toList();
    }

    public UserResponse changeUserStatus(Integer id, StatusUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên: " + id));
        user.setStatus(request.status().trim().toUpperCase());
        return toResponse(userRepository.save(user));
    }

    public ResponseEntity<Map<String, Object>> login(LoginRequest request) {
        return userRepository.findByUsernameIgnoreCase(request.username().trim())
                .map(u -> {
                    if (!"ACTIVE".equalsIgnoreCase(u.getStatus())) {
                        return ResponseEntity.status(403).body(Map.<String, Object>of(
                                "message", "Tài khoản đã bị khóa (INACTIVE)"
                        ));
                    }
                    return ResponseEntity.ok(Map.of(
                            "message", "Đăng nhập thành công",
                            "user", toResponse(u),
                            "permissions", getPermissionsForRole(u.getRole())
                    ));
                })
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of(
                        "message", "Không tìm thấy tài khoản: " + request.username()
                )));
    }

    public ResponseEntity<Map<String, Object>> validateUserRole(Integer id, String requiredRole) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tồn tại nhân viên có ID = " + id));

        String actualRole = user.getRole();
        boolean isActive = "ACTIVE".equalsIgnoreCase(user.getStatus());
        boolean hasRole = requiredRole.equalsIgnoreCase(actualRole) || "WAREHOUSE_MANAGER".equalsIgnoreCase(actualRole);

        return ResponseEntity.ok(Map.of(
                "valid", isActive && hasRole,
                "user", toResponse(user),
                "requiredRole", requiredRole,
                "actualRole", actualRole
        ));
    }

    private List<String> getPermissionsForRole(String role) {
        return switch (role.toUpperCase()) {
            case "WAREHOUSE_MANAGER" -> List.of("CREATE_ORDER", "APPROVE_ORDER", "CREATE_GRN", "COMPLETE_GRN", "UPDATE_INVENTORY");
            case "WAREHOUSE_KEEPER" -> List.of("CREATE_GRN", "COMPLETE_GRN", "UPDATE_INVENTORY");
            case "PURCHASING_STAFF" -> List.of("CREATE_ORDER", "VIEW_LOW_STOCK");
            default -> List.of("VIEW_ONLY");
        };
    }
}
