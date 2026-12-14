package com.tracklite.controller;

import com.tracklite.repository.TrackerRepository;
import com.tracklite.repository.TrackerRepository.ConversionResult;
import com.tracklite.service.ValidationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ConversionController {

    private final TrackerRepository repo;
    private final ValidationService validation;

    public ConversionController(TrackerRepository repo, ValidationService validation) {
        this.repo = repo;
        this.validation = validation;
    }

    public record ConversionRequest(String clickId) {}

    @PostMapping("/conversions")
    public ResponseEntity<?> record(@RequestBody ConversionRequest req) {
        String clickId;
        try {
            clickId = validation.validateClickId(req.clickId());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }

        ConversionResult result = repo.recordConversion(clickId);
        return switch (result) {
            case RECORDED -> ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("status", "recorded", "clickId", clickId));
            case DUPLICATE -> ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Conversion already recorded for this click."));
            case UNKNOWN_CLICK -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Unknown click ID."));
        };
    }
}
