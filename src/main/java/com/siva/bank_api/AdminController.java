
package com.siva.bank_api;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.siva.bank_api.dto.AdminUserDto;
import com.siva.bank_api.service.AdminReportService;
import com.siva.bank_api.service.AdminUserService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminReportService adminReportService;
    private final AdminUserService adminUserService;

    public AdminController(
            AdminReportService adminReportService,
            AdminUserService adminUserService) {

        this.adminReportService = adminReportService;
        this.adminUserService = adminUserService;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        return adminReportService.getDashboardStatistics();
    }

    @GetMapping("/report")
    public String getReport() {
        return adminReportService.getAdminReport();
    }

    @GetMapping("/users")
    public List<AdminUserDto> getAllUsers() {
        return adminUserService.getAllUsers();
    }
}
