package com.stee.itcp.swe.repositories;

import com.stee.itcp.swe.entities.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, String> {

    List<Restaurant> findBySessionId(String sessionId);

    Optional<Restaurant> findBySessionIdAndCreatedBy(String sessionId, String createdBy);

}
