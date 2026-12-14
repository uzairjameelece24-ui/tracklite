package com.tracklite.controller;

import com.tracklite.repository.TrackerRepository;
import com.tracklite.repository.TrackerRepository.CampaignRow;
import com.tracklite.repository.TrackerRepository.CampaignStats;
import com.tracklite.service.ValidationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CampaignController {

    private static final String CODE_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final TrackerRepository repo;
    private final ValidationService validation;

    public CampaignController(TrackerRepository repo, ValidationService validation) {
        this.repo = repo;
        this.validation = validation;
    }

    public record CreateCampaignRequest(String name, String destinationUrl) {}

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/campaigns")
    public List<CampaignStats> list() {
        return repo.listCampaignStats();
    }

    @PostMapping("/campaigns")
    public ResponseEntity<?> create(@RequestBody CreateCampaignRequest req) {
        try {
            String name = validation.validateName(req.name());
            String destinationUrl = validation.validateDestinationUrl(req.destinationUrl());
            String code = generateCode(8);
            CampaignRow created = repo.createCampaign(name, code, destinationUrl);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String generateCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
