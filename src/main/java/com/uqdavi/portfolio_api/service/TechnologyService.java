package com.uqdavi.portfolio_api.service;

import com.uqdavi.portfolio_api.dto.TechnologyRequest;
import com.uqdavi.portfolio_api.dto.TechnologyResponse;
import com.uqdavi.portfolio_api.entity.Technology;
import com.uqdavi.portfolio_api.exception.ConflictException;
import com.uqdavi.portfolio_api.exception.ResourceNotFoundException;
import com.uqdavi.portfolio_api.repository.ProjectRepository;
import com.uqdavi.portfolio_api.repository.TechnologyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TechnologyService {

    private final TechnologyRepository technologyRepository;
    private final ProjectRepository projectRepository;

    public TechnologyService(TechnologyRepository technologyRepository,
                             ProjectRepository projectRepository) {
        this.technologyRepository = technologyRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true) // Se algo falhar no meio, o banco desfaz o que já tinha mexido
    public List<TechnologyResponse> findAll() {
        return technologyRepository.findAllByOrderByNameAsc()
                .stream()
                .map(TechnologyResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TechnologyResponse findById(Long id) {
        return TechnologyResponse.from(getTechnologyOrThrow(id));
    }

    @Transactional
    public TechnologyResponse create(TechnologyRequest request) {
        String name = request.name().trim();
        if (technologyRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Technology already exists with name '" + name + "'");
        }
        Technology saved = technologyRepository.save(new Technology(name));
        return TechnologyResponse.from(saved);
    }

    @Transactional
    public TechnologyResponse update(Long id, TechnologyRequest request) {
        Technology technology = getTechnologyOrThrow(id);
        String name = request.name().trim();
        if (technologyRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Technology already exists with name '" + name + "'");
        }
        technology.setName(name);
        return TechnologyResponse.from(technology);
    }

    @Transactional
    public void delete(Long id) {
        Technology technology = getTechnologyOrThrow(id);
        if (projectRepository.existsByTechnologies_Id(id)) {
            throw new ConflictException(
                    "Technology '" + technology.getName()
                            + "' is used by one or more projects and cannot be deleted");
        }
        technologyRepository.delete(technology);
    }

    private Technology getTechnologyOrThrow(Long id) {
        return technologyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technology not found with id " + id));
    }

}
