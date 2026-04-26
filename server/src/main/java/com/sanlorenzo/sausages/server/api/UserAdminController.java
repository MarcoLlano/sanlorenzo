package com.sanlorenzo.sausages.server.api;

import com.sanlorenzo.sausages.server.api.dto.CreateUserRequest;
import com.sanlorenzo.sausages.server.api.dto.UserSummaryDto;
import com.sanlorenzo.sausages.server.service.UserAdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserAdminController {

    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserSummaryDto> list() {
        return userAdminService.listUsers();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserSummaryDto create(@Valid @RequestBody CreateUserRequest request) {
        return userAdminService.createUser(request);
    }
}
