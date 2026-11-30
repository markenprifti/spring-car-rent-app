package com.finalexample.demo.repository;


import com.finalexample.demo.model.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByListingIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long listingId, LocalDate newEndDate, LocalDate newStartDate);
    
    Page<Reservation> findAllByUsername(String username, Pageable pageable);
}
