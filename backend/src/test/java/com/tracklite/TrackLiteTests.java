package com.tracklite;

import com.tracklite.controller.ConversionController;
import com.tracklite.controller.ConversionController.ConversionRequest;
import com.tracklite.controller.TrackingController;
import com.tracklite.repository.TrackerRepository;
import com.tracklite.repository.TrackerRepository.CampaignRow;
import com.tracklite.repository.TrackerRepository.ConversionResult;
import com.tracklite.service.ValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TrackLiteTests {

    private final ValidationService validation = new ValidationService("demo-shop.vercel.app");

    @Test
    void validationAcceptsValidInputsAndRejectsInvalidOnes() {
        assertEquals("Spring Sale", validation.validateName("  Spring Sale  "));
        assertThrows(IllegalArgumentException.class, () -> validation.validateName(" "));
        assertThrows(IllegalArgumentException.class, () -> validation.validateName("a".repeat(101)));

        assertEquals(
                "https://demo-shop.vercel.app/shop",
                validation.validateDestinationUrl("https://demo-shop.vercel.app/shop")
        );
        assertThrows(IllegalArgumentException.class, () ->
                validation.validateDestinationUrl("https://evil.com/phish"));
        assertThrows(IllegalArgumentException.class, () ->
                validation.validateDestinationUrl("ftp://demo-shop.vercel.app/shop"));
        assertThrows(IllegalArgumentException.class, () ->
                validation.validateDestinationUrl("https://demo-shop.vercel.app/" + "a".repeat(500)));

        assertEquals("abc-123", validation.validateClickId("abc-123"));
        assertThrows(IllegalArgumentException.class, () -> validation.validateClickId("bad click!"));
    }

    @Test
    void redirectRecordsClickAndAppendsClickId() {
        TrackerRepository repo = mock(TrackerRepository.class);
        when(repo.findCampaignByCode("abc12345"))
                .thenReturn(Optional.of(new CampaignRow(1L, "Test", "abc12345", "https://demo-shop.vercel.app/shop")));

        TrackingController controller = new TrackingController(repo, validation);
        ResponseEntity<?> res = controller.trackAndRedirect("abc12345");

        assertEquals(HttpStatus.FOUND, res.getStatusCode());
        String location = res.getHeaders().getFirst(HttpHeaders.LOCATION);
        assertNotNull(location);
        assertTrue(location.startsWith("https://demo-shop.vercel.app/shop?click_id="));
        verify(repo, times(1)).recordClick(eq(1L), anyString());
    }

    @Test
    void redirectReturns404ForUnknownOrInvalidCode() {
        TrackerRepository repo = mock(TrackerRepository.class);
        when(repo.findCampaignByCode("missing1")).thenReturn(Optional.empty());

        TrackingController controller = new TrackingController(repo, validation);
        assertEquals(HttpStatus.NOT_FOUND, controller.trackAndRedirect("missing1").getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.trackAndRedirect("bad-code!").getStatusCode());
        verifyNoMoreInteractions(repo);
    }

    @Test
    void conversionHandlesSuccessDuplicateAndUnknownClick() {
        TrackerRepository repo = mock(TrackerRepository.class);
        when(repo.recordConversion("click-1")).thenReturn(ConversionResult.RECORDED);
        when(repo.recordConversion("click-dup")).thenReturn(ConversionResult.DUPLICATE);
        when(repo.recordConversion("click-404")).thenReturn(ConversionResult.UNKNOWN_CLICK);

        ConversionController controller = new ConversionController(repo, validation);

        assertEquals(HttpStatus.CREATED, controller.record(new ConversionRequest("click-1")).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, controller.record(new ConversionRequest("click-dup")).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.record(new ConversionRequest("click-404")).getStatusCode());
    }
}
