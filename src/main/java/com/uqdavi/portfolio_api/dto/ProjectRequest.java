package com.uqdavi.portfolio_api.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProjectRequest(

        @NotBlank(message = "title is required")
        @Size(max = 150, message = "title must have at most 150 characters")
        String title,

        @NotBlank(message = "description is required")
        String description,

        @Size(max = 500, message = "imageUrl must have at most 500 characters")
        @Pattern(regexp = "^https?://\\S+$", message = "imageUrl must be a valid http(s) URL")
        String imageUrl,

        @NotBlank(message = "repoUrl is required")
        @Size(max = 500, message = "repoUrl must have at most 500 characters")
        @Pattern(regexp = "^https?://\\S+$", message = "repoUrl must be a valid http(s) URL")
        String repoUrl,

        @Size(max = 500, message = "liveUrl must have at most 500 characters")
        @Pattern(regexp = "^https?://\\S+$", message = "liveUrl must be a valid http(s) URL")
        String liveUrl,

        Boolean vibecoded,

        @PositiveOrZero(message = "displayOrder must be zero or greater")
        Integer displayOrder,

        @NotNull(message = "technologyIds is required (use an empty list for none)")
        Set<@NotNull(message = "technologyIds must not contain null") Long> technologyIds
) {
}