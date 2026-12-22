package com.uqdavi.portfolio_api.repository;

import com.uqdavi.portfolio_api.entity.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @EntityGraph(attributePaths = "technologies")
    List<Project> findAllByOrderByDisplayOrderAscIdAsc();

    @Override
    @EntityGraph(attributePaths = "technologies")
    Optional<Project> findById(Long id);

    boolean existsByTechnologies_Id(Long technologyId);

}
