
package com.siva.bank_api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.siva.bank_api.dto.BranchCreateRequest;
import com.siva.bank_api.dto.BranchResponse;
import com.siva.bank_api.service.BranchService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/branches")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<BranchResponse> getAllBranches() {

        return branchService.getAllBranches();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createBranch(
            @Valid @RequestBody BranchCreateRequest request) {

        try {

            BranchResponse response =
                    branchService.createBranch(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalStateException exception) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", exception.getMessage()));
        }
    }
}
