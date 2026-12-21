package com.uqdavi.portfolio_api.dto;

import com.uqdavi.portfolio_api.entity.Project;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public record ProjectResponse(
        Long id,
        String title,
        String description,
        String imageUrl,
        String repoUrl,
        String liveUrl,
        boolean vibecoded,
        int displayOrder,
        List<TechnologyResponse> technologies,
        Instant createdAt,
        Instant updatedAt
) {

    public static ProjectResponse from(Project project) {
        List<TechnologyResponse> technologies = project.getTechnologies().stream()
                .map(TechnologyResponse::from)
                .sorted(Comparator.comparing(TechnologyResponse::name, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getImageUrl(),
                project.getRepoUrl(),
                project.getLiveUrl(),
                project.isVibecoded(),
                project.getDisplayOrder(),
                technologies,
                project.getCreatedAt(),
                project.getUpdatedAt());
    }
}