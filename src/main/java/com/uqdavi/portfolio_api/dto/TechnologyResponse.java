package com.uqdavi.portfolio_api.dto;

import com.uqdavi.portfolio_api.entity.Technology;

public record TechnologyResponse(Long id, String name) {

    public static TechnologyResponse from(Technology technology) {
        return new TechnologyResponse(technology.getId(), technology.getName());
    }

}
