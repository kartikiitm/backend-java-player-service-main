package com.app.playerservicejava.repository;
import com.app.playerservicejava.model.Player;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlayerRepository extends JpaRepository<Player, String> {

    List<Player> findByFirstNameAndLastName(String firstName, String lastName);
    List<Player> findByDeathYear(String deathYear);

    @Query(value = "select * from PLAYERS where BIRTHYEAR = :year", nativeQuery = true)
    List<Player> findByBirthYear(@Param("year") String year); 
}
