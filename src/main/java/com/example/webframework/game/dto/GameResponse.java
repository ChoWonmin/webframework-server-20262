package com.example.webframework.game.dto;

public record GameResponse(
        boolean playing, // 게임 진행 여부
        Long drawerId, // 출제자 ID
        String word, // 제시어 (출제자가 아니면 Null)
        Long winnerId,
        String winnerNickname
) {
}
