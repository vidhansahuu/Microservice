package com.PropertyService.Repository;

import com.PropertyService.Entity.RoomAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RoomAvailabilityRepository extends JpaRepository<RoomAvailability,Long> {


  List<RoomAvailability> findByRoomId(long id);
  @Query("Select ra from RoomAvailability ra where ra.id=:id and ra.availableDate=:date")
  public RoomAvailability getRooms(@Param("id") long id ,@Param("date") LocalDate date);

     }
