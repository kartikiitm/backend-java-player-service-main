package com.app.playerservicejava.controller;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.service.PlayerService;
import com.app.playerservicejava.exception.PlayerNotFoundException;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "v1/players", produces = { MediaType.APPLICATION_JSON_VALUE })
public class PlayerController {
    @Resource
    private PlayerService playerService;

    @GetMapping(params = "id")
    public ResponseEntity<Player> getPlayerByRequestParamId(@RequestParam("id") String id) {
        return playerService.getPlayerById(id)
                .map(player -> new ResponseEntity<>(player, HttpStatus.OK))
                .orElseThrow(() -> new PlayerNotFoundException(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Player> getPlayerById(@PathVariable("id") String id) {
        return playerService.getPlayerById(id)
                .map(player -> new ResponseEntity<>(player, HttpStatus.OK))
                .orElseThrow(() -> new PlayerNotFoundException(id));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchByFirstAndLastName(@RequestParam("firstName") String firstName, @RequestParam("lastName") String lastName) {
        var players = playerService.findByFirstNameAndLastName(firstName, lastName);
        if (players.isEmpty()) {
            return new ResponseEntity<>("No players found for given names", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(players, HttpStatus.OK);
    }

    @GetMapping(value = "/search", params = "birthYear")
    public ResponseEntity<?> findByBirthYear(@RequestParam("birthYear") String birthYear) {
        var players = playerService.findByBirthYear(birthYear);
        if (players == null || players.isEmpty()) {
            return new ResponseEntity<>("No players found for birthYear=" + birthYear, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(players, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePlayerById(@PathVariable("id") String id) {
        boolean deleted = playerService.deletePlayerById(id);
        if (deleted) {
            return new ResponseEntity<>("Player deleted successfully", HttpStatus.OK);
        } else {
            throw new PlayerNotFoundException(id);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Player> updatePlayerById(@PathVariable("id") String id, @RequestBody Player updatedPlayer) {
        return playerService.updatePlayerById(id, updatedPlayer)
                .map(player -> new ResponseEntity<>(player, HttpStatus.OK))
                .orElseThrow(() -> new PlayerNotFoundException(id));
    }

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<?> getPlayers() {
        var players = playerService.getPlayers();
        return new ResponseEntity<>(players, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Player> createPlayer(@RequestBody Player player) {
        Player created = playerService.createPlayer(player);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
}
