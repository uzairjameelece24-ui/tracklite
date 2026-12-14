package com.tracklite.controller;

import com.tracklite.repository.TrackerRepository;
import com.tracklite.repository.TrackerRepository.CampaignRow;
import com.tracklite.service.ValidationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
public class TrackingController {

    private final TrackerRepository repo;
    private final ValidationService validation;

    public TrackingController(TrackerRepository repo, ValidationService validation) {
        this.repo = repo;
        this.validation = validation;
    }

    @GetMapping("/t/{code}")
    public ResponseEntity<?> trackAndRedirect(@PathVariable String code) {
        String validCode = validation.validateCode(code);
        if (validCode == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Campaign not found."));
        }

        Optional<CampaignRow> campaignOpt = repo.findCampaignByCode(validCode);
        if (campaignOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Campaign not found."));
        }

        CampaignRow campaign = campaignOpt.get();
        String clickId = UUID.randomUUID().toString();
        repo.recordClick(campaign.id(), clickId);

        String separator = campaign.destinationUrl().contains("?") ? "&" : "?";
        URI target = URI.create(campaign.destinationUrl() + separator + "click_id=" + clickId);

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, target.toString())
                .build();
    }
}
