
package com.siva.bank_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BranchCreateRequest(

        @NotBlank(message = "Branch code is required")
        @Pattern(
                regexp = "^[0-9]{4}$",
                message = "Branch code must contain exactly 4 digits"
        )
        String branchCode,

        @NotBlank(message = "Branch name is required")
        @Size(min = 2, max = 100,
                message = "Branch name must contain 2 to 100 characters")
        String branchName,

        @NotBlank(message = "IFSC code is required")
        @Pattern(
                regexp = "(?i)^[A-Z]{4}0[A-Z0-9]{6}$",
                message = "Invalid IFSC code format"
        )
        String ifscCode,

        @Size(max = 255, message = "Address cannot exceed 255 characters")
        String address,

        @Size(max = 100, message = "City cannot exceed 100 characters")
        String city,

        @Size(max = 100, message = "State cannot exceed 100 characters")
        String state
) {
}
