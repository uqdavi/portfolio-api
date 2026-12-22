package com.uqdavi.portfolio_api.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.uqdavi.portfolio_api.dto.ProjectRequest;
import com.uqdavi.portfolio_api.dto.ProjectResponse;
import com.uqdavi.portfolio_api.entity.Project;
import com.uqdavi.portfolio_api.entity.Technology;
import com.uqdavi.portfolio_api.exception.BadRequestException;
import com.uqdavi.portfolio_api.exception.ResourceNotFoundException;
import com.uqdavi.portfolio_api.repository.ProjectRepository;
import com.uqdavi.portfolio_api.repository.TechnologyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TechnologyRepository technologyRepository;

    public ProjectService(ProjectRepository projectRepository,
                          TechnologyRepository technologyRepository) {
        this.projectRepository = projectRepository;
        this.technologyRepository = technologyRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findAllByOrderByDisplayOrderAscIdAsc()
                .stream()
                .map(ProjectResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        return ProjectResponse.from(getProjectOrThrow(id));
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        Set<Technology> technologies = resolveTechnologies(request.technologyIds());

        Project project = new Project(
                request.title().trim(),
                request.description().trim(),
                request.imageUrl(),
                request.repoUrl(),
                request.liveUrl(),
                Boolean.TRUE.equals(request.vibecoded()),
                request.displayOrder() != null ? request.displayOrder() : 0,
                technologies);

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = getProjectOrThrow(id);
        Set<Technology> technologies = resolveTechnologies(request.technologyIds());

        project.update(
                request.title().trim(),
                request.description().trim(),
                request.imageUrl(),
                request.repoUrl(),
                request.liveUrl(),
                Boolean.TRUE.equals(request.vibecoded()),
                request.displayOrder() != null ? request.displayOrder() : 0,
                technologies);

        return ProjectResponse.from(project);
    }

    @Transactional
    public void delete(Long id) {
        Project project = getProjectOrThrow(id);
        projectRepository.delete(project);
    }

    private Project getProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + id));
    }

    private Set<Technology> resolveTechnologies(Set<Long> technologyIds) {
        List<Technology> found = technologyRepository.findAllById(technologyIds);

        if (found.size() != technologyIds.size()) {
            Set<Long> foundIds = found.stream()
                    .map(Technology::getId)
                    .collect(Collectors.toSet());
            List<Long> missing = technologyIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .sorted()
                    .toList();
            throw new BadRequestException("Technologies not found with ids " + missing);
        }

        return Set.copyOf(found);
    }
}