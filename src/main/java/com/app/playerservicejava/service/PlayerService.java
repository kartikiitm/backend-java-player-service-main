package com.app.playerservicejava.service;

import com.app.playerservicejava.exception.BadRequestException;
import com.app.playerservicejava.exception.DuplicatePlayerException;
import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.model.Players;
import com.app.playerservicejava.repository.PlayerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import io.micrometer.core.instrument.Counter;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;

import java.util.Optional;
import java.util.UUID;

@Service
public class PlayerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlayerService.class);

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private Counter cacheHitsCounter;

    @Autowired
    private Counter cacheMissesCounter;

    @Autowired
    private Counter cachePutsCounter;

    @Autowired
    private Counter cacheEvictionsCounter;

    @Cacheable(value = "allPlayers")
    public Players getPlayers() {
        LOGGER.info("Cache MISS for allPlayers (fetching from DB)");
        cacheMissesCounter.increment();
        Players players = new Players();
        playerRepository.findAll()
                .forEach(players.getPlayers()::add);
        cachePutsCounter.increment();
        return players;
    }

    @Cacheable(value = "players", key = "#playerId")
    public Optional<Player> getPlayerById(String playerId) {
        LOGGER.info("Cache MISS for playerId: {} (fetching from DB)", playerId);
        cacheMissesCounter.increment();
        Optional<Player> player = null;

        /* simulated network delay */
        try {
            player = playerRepository.findById(playerId);
            Thread.sleep((long)(Math.random() * 2000));
        } catch (Exception e) {
            LOGGER.error("message=Exception in getPlayerById; exception={}", e.toString());
            return Optional.empty();
        }
        if (player.isPresent()) {
            cachePutsCounter.increment();
        }
        return player;
    }
    public Player createPlayer(Player player) {
        if (player.getPlayerId() == null || player.getPlayerId().isEmpty()) {
            player.setPlayerId(UUID.randomUUID().toString());
            LOGGER.info("No playerId provided. Generated new UUID: {}", player.getPlayerId());
        } else {
            LOGGER.info("Using provided playerId: {}", player.getPlayerId());
            if (playerRepository.existsById(player.getPlayerId())) {
                throw new DuplicatePlayerException(player.getPlayerId());
            }
        }
        if (player.getFirstName() == null || player.getFirstName().isEmpty() ||
            player.getLastName() == null || player.getLastName().isEmpty()) {
            throw new BadRequestException("First name and last name are required");
        }
        LOGGER.info("Creating new player: {} {} (ID: {})", player.getFirstName(), player.getLastName(), player.getPlayerId());
        return playerRepository.save(player);
    }

    public java.util.List<Player> findByFirstNameAndLastName(String firstName, String lastName) {
        return playerRepository.findByFirstNameAndLastName(firstName, lastName);
    }

    @CacheEvict(value = "players", key = "#id")
    public boolean deletePlayerById(String id) {
        LOGGER.info("Evicting cache for playerId: {}", id);
        cacheEvictionsCounter.increment();
        if (playerRepository.existsById(id)) {
            playerRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @CachePut(value = "players", key = "#id")
    public Optional<Player> updatePlayerById(String id, Player updatedPlayer) {
        LOGGER.info("Updating cache for playerId: {}", id);
        cachePutsCounter.increment();
        return playerRepository.findById(id).map(existingPlayer -> {
            // Update fields (example for a few fields, add more as needed)
            existingPlayer.setFirstName(updatedPlayer.getFirstName());
            existingPlayer.setLastName(updatedPlayer.getLastName());
            existingPlayer.setBirthYear(updatedPlayer.getBirthYear());
            // ... update other fields as needed ...
            return playerRepository.save(existingPlayer);
        });
    }

    @Cacheable(value = "playersByBirthYear", key = "#year")
    public java.util.List<Player> findByBirthYear(String year) {
        LOGGER.info("Cache MISS for playersByBirthYear: {} (fetching from DB)", year);
        cacheMissesCounter.increment();
        java.util.List<Player> result = playerRepository.findByBirthYear(year);
        if (result != null && !result.isEmpty()) {
            cachePutsCounter.increment();
        }
        return result;
    }
}
