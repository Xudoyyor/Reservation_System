package school.sorokin.reservation.reservations.availability;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import school.sorokin.reservation.reservations.ReservationRepository;
import school.sorokin.reservation.reservations.ReservationStatus;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationAvailabilityService {
    private static final Logger log =  LoggerFactory.getLogger(ReservationAvailabilityService.class);
    private final ReservationRepository repository;

    public ReservationAvailabilityService(
            ReservationRepository reservationRepository
    ){
        this.repository = reservationRepository;
    }


    public boolean isReservationConflict(
            Long roomId,
            LocalDate startDate,
            LocalDate endDate
    ){
        List<Long> conflictingIds = repository.findConflictReservationIds(
                roomId,
                startDate,
                endDate,
                ReservationStatus.APPROVED
        );
        if(conflictingIds.isEmpty()){
            return true;
        }
        log.info("Conflicting with IDs ={}",conflictingIds);
        return false;
    }
}
