package com.stee.itcp.swe.repositories;

import com.stee.itcp.swe.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByNameAndPassword(String name, String password);

    @Query(value = "select * from worker where authorities like '%CREATE_SESSION%' order by created_date desc", nativeQuery = true)
    List<User> findAllRegisteredUsers();

    @Query(value = "select distinct name from worker where authorities like '%CREATE_SESSION%'", nativeQuery = true)
    Set<String> findAllRegisteredUsername();
}
