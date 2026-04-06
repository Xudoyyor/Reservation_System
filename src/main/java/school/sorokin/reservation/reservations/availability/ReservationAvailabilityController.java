package school.sorokin.reservation.reservations.availability;

import jakarta.validation.Valid;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import school.sorokin.reservation.reservations.ReservationController;

import java.util.Objects;

@RestController
@RequestMapping("/reservatoin/availibility")
public class ReservationAvailabilityController {
    private static final Logger log =  LoggerFactory.getLogger(ReservationAvailabilityController.class);

    private ReservationAvailabilityService service;

    public ReservationAvailabilityController(
            ReservationAvailabilityService service
    ){
        this.service = service;
    }

    ResponseEntity<CheckAvailbilityResponse> checkAvailability(
            @Valid CheckAvailbilityRequest request
    ){
        log.info("Called method checkAvailability request={}",request);
        boolean isAvailable = service.isReservationConflict(
                request.roomId(),
                request.startDate(),
                request.endDate()
        );
        var message = isAvailable
                ? "Room available to reservation"
                : "Room not available to reservation";
        var status = isAvailable
                ? AvailibilityStatus.AVAILIBILITY
                : AvailibilityStatus.RESERVED;
        return ResponseEntity.status(200).body(new CheckAvailbilityResponse(message,status));
    }

}
