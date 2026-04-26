package com.sanlorenzo.sausages.server.service;

import com.sanlorenzo.sausages.server.api.dto.CreateUserRequest;
import com.sanlorenzo.sausages.server.api.dto.UserSummaryDto;
import com.sanlorenzo.sausages.server.domain.AppUser;
import com.sanlorenzo.sausages.server.repo.AppUserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserAdminService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserAdminService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDto> listUsers() {
        return users.findAll().stream()
                .map(u -> new UserSummaryDto(u.getId(), u.getUsername(), u.getRole(), u.getFullName(), u.isEnabled()))
                .sorted((a, b) -> a.username().compareToIgnoreCase(b.username()))
                .toList();
    }

    @Transactional
    public UserSummaryDto createUser(CreateUserRequest req) {
        if (users.findByUsername(req.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        AppUser u = new AppUser();
        u.setUsername(req.username().trim());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(req.role());
        u.setFullName(req.fullName());
        u.setEnabled(true);
        AppUser saved = users.save(u);
        return new UserSummaryDto(saved.getId(), saved.getUsername(), saved.getRole(), saved.getFullName(), saved.isEnabled());
    }
}
