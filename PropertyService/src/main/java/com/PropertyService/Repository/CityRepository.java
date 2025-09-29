package com.PropertyService.Repository;

import com.PropertyService.Entity.City;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CityRepository extends JpaRepository<City,Long> {

    City findByName(String cityname);
}
