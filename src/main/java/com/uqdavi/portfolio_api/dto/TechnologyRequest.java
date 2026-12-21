package com.uqdavi.portfolio_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TechnologyRequest(
        @NotBlank(message = "name is required")
        @Size(max = 50, message = "name must have at most 50 characters")
        String name
) {
}
