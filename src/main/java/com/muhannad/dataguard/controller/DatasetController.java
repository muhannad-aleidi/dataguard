package com.muhannad.dataguard.controller;

import com.muhannad.dataguard.dto.DatasetRequest;
import com.muhannad.dataguard.dto.DatasetResponse;
import com.muhannad.dataguard.model.Classification;
import com.muhannad.dataguard.service.DatasetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/datasets")
public class DatasetController {

    private final DatasetService service;

    public DatasetController(DatasetService service) {
        this.service = service;
    }

    @GetMapping
    public List<DatasetResponse> list(@RequestParam(required = false) Classification classification,
                                      @RequestParam(required = false) String search) {
        return service.findAll(classification, search);
    }

    @GetMapping("/{id}")
    public DatasetResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DatasetResponse create(@Valid @RequestBody DatasetRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DatasetResponse update(@PathVariable Long id, @Valid @RequestBody DatasetRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
