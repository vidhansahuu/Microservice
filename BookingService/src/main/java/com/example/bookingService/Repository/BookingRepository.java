package com.example.bookingService.Repository;

import com.example.bookingService.Entity.Bookings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Bookings,Long> {
}
