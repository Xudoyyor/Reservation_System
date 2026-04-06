package school.sorokin.reservation.reservations;

import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public Reservation toDomain(
            ReservationEntity reservation
    ){
        return new Reservation(
                reservation.getId(),
                reservation.getUserId(),
                reservation.getRoomId(),
                reservation.getStart_date(),
                reservation.getEnd_date(),
                reservation.getStatus()
        );

    }




    public ReservationEntity toEntity(
            Reservation reservation
    ){
        return new ReservationEntity(
                reservation.id(),
                reservation.userId(),
                reservation.roomId(),
                reservation.startDate(),
                reservation.endDate(),
                reservation.status()
        );

    }

}
