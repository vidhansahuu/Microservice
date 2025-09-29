package com.PropertyService.Repository;

import com.PropertyService.Entity.Area;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AreaRepository extends JpaRepository<Area,Long> {

    Area findByName(String areaName);
}
