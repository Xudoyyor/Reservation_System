package school.sorokin.reservation.reservations;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import school.sorokin.reservation.reservations.availability.ReservationAvailabilityService;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReservationService {
    private static final Logger log =  LoggerFactory.getLogger(ReservationController.class);
    private final ReservationRepository repository;
    private final ReservationMapper mapper;
    private final ReservationAvailabilityService availabilityService;


    public ReservationService(
            ReservationRepository repository,
            ReservationMapper mapper, ReservationAvailabilityService availabilityService
    ){
        this.repository = repository;
        this.mapper = mapper;
        this.availabilityService = availabilityService;
    }
    public Reservation getReservationById(Long id) {

        ReservationEntity reservationEntity =  repository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("Not found element by id: " + id));


        return mapper.toDomain(reservationEntity);
    }




    public List<Reservation> searchAllByFilter(
            ReservationSearchFilter filter
    ) {

        int pageSize = filter.PageSize() != null
                ? filter.PageSize() : 10;
        int pageNumber = filter.PageNumber() != null
                ? filter.PageNumber() : 0;

        var pageable = Pageable
                .ofSize(pageSize)
                .withPage(pageNumber);

        List<ReservationEntity> allEntities = repository.searchAllByFilter(
                filter.roomId(),
                filter.userId(),
                pageable
        );

        return allEntities.stream()
                .map(mapper::toDomain).toList();

    }







    public Reservation createReservation(Reservation reservationToCreate) {
        if (reservationToCreate.id() != null) {
            throw new IllegalArgumentException("Id should be empty");
        }
        if (reservationToCreate.status() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }

        var entityToSave = mapper.toEntity(reservationToCreate);
        entityToSave.setStatus(ReservationStatus.PENDING);



        var savedEntity = repository.save(entityToSave);
        return mapper.toDomain(savedEntity);
    }





    public Reservation updateReservation(
            Long id,
            Reservation reservationToUpdate
    ) {



        var reservationEntity = repository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("Not found reservation by id="+id));


        if(reservationEntity.getStatus() != ReservationStatus.PENDING){
            throw new IllegalStateException("Cannot modify reservation: status=" + reservationEntity.getStatus());
        }


        var reservationToSave = mapper.toEntity(reservationToUpdate);
        reservationToSave.setId(reservationEntity.getId());
        reservationToSave.setStatus(ReservationStatus.PENDING);

        var updetedReservation = repository.save(reservationToSave);
        return mapper.toDomain(updetedReservation);
    };






    @Transactional
    public void cancelReservation(Long id) {
        if(!repository.existsById(id)){
            throw new EntityNotFoundException("Not found element by id: " + id);
        }
        repository.setStatus(id,ReservationStatus.CANCELLED);
        log.info("Successfully cancelled reservation: id={}",id);

    }


    public Reservation approveReservation(Long id) {
        var reservationEntity =  repository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("Not found reservation by id: " + id));



        if(reservationEntity.getStatus() != ReservationStatus.PENDING){
            throw new IllegalStateException("Cannot approve reservation: status=" + reservationEntity.getStatus());
        }


        var isAvailableToApprove  = availabilityService.isReservationConflict(
                reservationEntity.getRoomId(),
                reservationEntity.getStart_date(),
                reservationEntity.getEnd_date()
        );
        if(isAvailableToApprove){
            throw new IllegalStateException("Cannot approve reservation because of conflict");
        }
        reservationEntity.setStatus(ReservationStatus.APPROVED);
        repository.save(reservationEntity);
        return mapper.toDomain(reservationEntity);


    }


}
