package com.stee.itcp.swe.repositories;

import com.stee.itcp.swe.entities.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, String> {

    Optional<Session> findByIdAndCreatedBy(String sessionId, String createdBy);

    @Modifying
    @Query(value = "update session set first_submission_user = :userId where id = :sessionId and first_submission_user is null", nativeQuery = true)
    long updateFirstSubmissionUser(@Param("sessionId") String sessionId, @Param("userId") String userId);

    @Modifying
    @Query(value = "update session set restaurant_chosen = :restaurantChosen where id = :sessionId and restaurant_chosen is null", nativeQuery = true)
    long updateRestaurantChosen(@Param("sessionId") String sessionId, @Param("restaurantChosen") String restaurantChosen);

}
