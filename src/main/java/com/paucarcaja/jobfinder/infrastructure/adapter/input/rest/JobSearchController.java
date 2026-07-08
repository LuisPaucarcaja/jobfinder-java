package com.paucarcaja.jobfinder.infrastructure.adapter.input.rest;

import com.paucarcaja.jobfinder.application.port.input.ISearchJobsUseCase;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/jobs")
public class JobSearchController {

    private final ISearchJobsUseCase jobSearchUseCase;


    @GetMapping
    public ResponseEntity<?> scrapeIndeed(@RequestParam String countryCode,
                                          @RequestParam String keyword,
                                          @RequestParam JobSource source){
        return ResponseEntity.ok(jobSearchUseCase.search(countryCode, keyword, source));
    }
}
