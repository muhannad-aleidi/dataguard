package com.muhannad.dataguard.controller;

import com.muhannad.dataguard.dto.QualityReportResponse;
import com.muhannad.dataguard.service.QualityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class QualityController {

    private final QualityService service;

    public QualityController(QualityService service) {
        this.service = service;
    }

    /** Upload a CSV file and run a quality assessment against the given dataset. */
    @PostMapping(value = "/datasets/{id}/quality-reports", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public QualityReportResponse assess(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        return service.assess(id, file);
    }

    /** All assessments for a dataset, newest first, to track quality over time. */
    @GetMapping("/datasets/{id}/quality-reports")
    public List<QualityReportResponse> history(@PathVariable Long id) {
        return service.history(id);
    }

    @GetMapping("/quality-reports/{reportId}")
    public QualityReportResponse get(@PathVariable Long reportId) {
        return service.findReport(reportId);
    }
}
