package com.example.bookingService.Repository;

import com.example.bookingService.Entity.BookingDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingsDateRepository extends JpaRepository<BookingDate,Long> {
}
