package school.sorokin.reservation.reservations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/reservation")
public class ReservationController {

    private static final Logger log =  LoggerFactory.getLogger(ReservationController.class);

    private final ReservationService reservationService;


    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(
           @PathVariable("id") Long id
    ){
        try{
            log.info("Called getReservationById id={}:", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(reservationService.getReservationById(id));
        }catch (NoSuchElementException e){
            return ResponseEntity.status(404).build();
        }

    }


    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations(
            @RequestParam(name = "roomId",required = false) Long roomId,
            @RequestParam(name ="userId",required = false) Long userId,
            @RequestParam(name ="PageSize",required = false) Integer PageSize,
            @RequestParam(name ="PageNumber",required = false) Integer PageNumber
    ){
        var filter = new ReservationSearchFilter(
                roomId,
                userId,
                PageSize,
                PageNumber
        );
        log.info("Called getAllReservations");
        return ResponseEntity.ok(reservationService.searchAllByFilter(filter));

    }


    @PostMapping
    public ResponseEntity<Reservation> createReservation(
            @RequestBody Reservation reservationToCreate
    ){
        log.info("Called createReservation");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(reservationToCreate));
    }


    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(
            @PathVariable("id") Long id,
            @RequestBody Reservation reservationToUpdate
    ){
        log.info("Called updateReservation id={} , reservationToUpdate={}" ,id,reservationToUpdate);
        var updeted =  reservationService.updateReservation(id,reservationToUpdate);
        return ResponseEntity.ok(updeted);

    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Void> deleteReservation(
            @PathVariable("id") Long id
    ){
        try{
            log.info("Called deleteReservation id={}",id);
            reservationService.cancelReservation(id);
            return ResponseEntity.ok().build();
        }catch (NoSuchElementException e){
            return ResponseEntity.status(404).build();
        }
    }


    @PostMapping("/{id}/approve")
    public ResponseEntity<Reservation> approveReservation(
            @PathVariable("id") Long id
    ){
        log.info("Called approveReservation: id={}",id);
        var reservation = reservationService.approveReservation(id);
        return ResponseEntity.ok(reservation);
    }
}




