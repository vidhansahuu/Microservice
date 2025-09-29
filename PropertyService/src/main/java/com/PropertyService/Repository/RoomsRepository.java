package com.PropertyService.Repository;

import com.PropertyService.Entity.Rooms;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomsRepository extends JpaRepository<Rooms,Long> {
}
