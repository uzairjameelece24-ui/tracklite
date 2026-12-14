package com.tracklite.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;

@Service
public class ValidationService {

    private final String allowedRedirectHost;

    public ValidationService(@Value("${tracklite.allowed-redirect-host}") String allowedRedirectHost) {
        this.allowedRedirectHost = allowedRedirectHost;
    }

    public String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Campaign name is required.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("Campaign name must be 100 characters or fewer.");
        }
        return trimmed;
    }

    public String validateDestinationUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Destination URL is required.");
        }
        String trimmed = url.trim();
        if (trimmed.length() > 500) {
            throw new IllegalArgumentException("Destination URL must be 500 characters or fewer.");
        }
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Destination URL is invalid.");
        }
        String scheme = uri.getScheme();
        if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("Destination URL must use http or https.");
        }
        String host = uri.getHost();
        if (host == null || !host.equalsIgnoreCase(allowedRedirectHost)) {
            throw new IllegalArgumentException("Redirects are only allowed to " + allowedRedirectHost + ".");
        }
        return trimmed;
    }

    public String validateClickId(String clickId) {
        if (clickId == null || clickId.isBlank()) {
            throw new IllegalArgumentException("Click ID is required.");
        }
        String trimmed = clickId.trim();
        if (trimmed.length() > 64 || !trimmed.matches("^[a-zA-Z0-9-]+$")) {
            throw new IllegalArgumentException("Invalid Click ID format.");
        }
        return trimmed;
    }

    public String validateCode(String code) {
        if (code == null || code.isBlank() || code.length() > 16 || !code.matches("^[a-zA-Z0-9]+$")) {
            return null;
        }
        return code;
    }
}
