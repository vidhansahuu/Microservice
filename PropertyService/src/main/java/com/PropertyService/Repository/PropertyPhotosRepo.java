package com.PropertyService.Repository;

import com.PropertyService.Entity.PropertyPhotos;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyPhotosRepo extends JpaRepository<PropertyPhotos,Long> {

  // List<PropertyPhotos> findByProperty_id(long id);
}
