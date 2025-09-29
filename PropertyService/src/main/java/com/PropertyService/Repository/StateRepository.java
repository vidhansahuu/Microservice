package com.PropertyService.Repository;

import com.PropertyService.Entity.State;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StateRepository extends JpaRepository<State,Long> {
    State findByName(String statename);
}
