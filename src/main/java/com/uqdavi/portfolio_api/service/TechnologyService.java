package com.uqdavi.portfolio_api.service;

import com.uqdavi.portfolio_api.dto.TechnologyRequest;
import com.uqdavi.portfolio_api.dto.TechnologyResponse;
import com.uqdavi.portfolio_api.entity.Technology;
import com.uqdavi.portfolio_api.repository.TechnologyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TechnologyService {

    private final TechnologyRepository technologyRepository;

    public TechnologyService(TechnologyRepository technologyRepository) {
        this.technologyRepository = technologyRepository;
    }

    @Transactional(readOnly = true) // Se algo falhar no meio, o banco desfaz o que já tinha mexido
    public List<TechnologyResponse> findAll() {
        return technologyRepository.findAllByOrderByNameAsc()
                .stream()
                .map(TechnologyResponse::from)
                .toList();
    }

    @Transactional
    public TechnologyResponse create(TechnologyRequest request) {
        Technology technology = new Technology(request.name().trim());
        Technology saved = technologyRepository.save(technology);
        return TechnologyResponse.from(saved);
    }

}
