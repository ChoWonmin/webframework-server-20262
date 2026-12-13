package com.example.webframework.game.dto;

public record GameState (
        Long drawerId,
        String word,
        Long winnerId,
        String winnerNickname
) { }
