
package com.siva.bank_api;

import java.util.Map;

import com.siva.bank_api.dto.AjaxAccountForm;
import com.siva.bank_api.service.AjaxAccountService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;

@RestController
public class AjaxController {

    private final AjaxAccountService ajaxAccountService;

    public AjaxController(AjaxAccountService ajaxAccountService) {
        this.ajaxAccountService = ajaxAccountService;
    }

    @PostMapping("/api/ajax-account")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createAccount(
            @Valid @RequestBody AjaxAccountForm form,
            Authentication authentication) {

        String result = ajaxAccountService.createAccount(
                form,
                form.getBranchId(),
                authentication.getName()
        );

        if (!result.startsWith("Account created successfully.")) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "success", false,
                            "message", result
                    ));
        }

        String accountNumber = result.substring(
                result.lastIndexOf(": ") + 2
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "success", true,
                        "message", result,
                        "accountNumber", accountNumber
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidationErrors(
                MethodArgumentNotValidException exception) {

        String errorMessage = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid account details.");

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "success", false,
                        "message", errorMessage
                ));
        }
}
