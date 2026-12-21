package com.uqdavi.portfolio_api.controller;

import com.uqdavi.portfolio_api.dto.TechnologyRequest;
import com.uqdavi.portfolio_api.dto.TechnologyResponse;
import com.uqdavi.portfolio_api.service.TechnologyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technologies")
public class TechnologyController {

    private final TechnologyService technologyService;

    public TechnologyController(TechnologyService technologyService) {
        this.technologyService = technologyService;
    }

    @GetMapping
    public List<TechnologyResponse> findAll() {
        return technologyService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TechnologyResponse create(@Valid @RequestBody TechnologyRequest request) {
        return technologyService.create(request);
    }

    @GetMapping("/{id}")
    public TechnologyResponse findById(@PathVariable Long id) {
        return technologyService.findById(id);
    }

    @PutMapping("/{id}")
    public TechnologyResponse update(@PathVariable Long id,
                                     @Valid @RequestBody TechnologyRequest request) {
        return technologyService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        technologyService.delete(id);
    }

}
