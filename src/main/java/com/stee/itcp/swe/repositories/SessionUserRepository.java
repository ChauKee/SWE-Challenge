package com.stee.itcp.swe.repositories;

import com.stee.itcp.swe.entities.SessionUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionUserRepository extends JpaRepository<SessionUser, String> {

    List<SessionUser> findByUserId(String userId);

    List<SessionUser> findBySessionId(String sessionId);

    Optional<SessionUser> findBySessionIdAndUserId(String sessionId, String userId);

}
