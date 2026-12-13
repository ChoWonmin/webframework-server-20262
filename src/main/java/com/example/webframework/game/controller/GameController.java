package com.example.webframework.game.controller;

import com.example.webframework.game.dto.DrawEvent;
import com.example.webframework.game.dto.GameEvent;
import com.example.webframework.game.dto.GameResponse;
import com.example.webframework.game.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat-rooms/{roomId}/game")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;
    private GameResponse gameResponse;
    private final SimpMessagingTemplate messagingTemplate;

    @GetMapping
    public GameResponse getGame(@PathVariable Long roomId, @AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.valueOf(jwt.getSubject());

        return gameService.getGame(roomId, accountId);
    }

    @PostMapping("/start")
    public GameResponse startGame(@PathVariable Long roomId, @AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.valueOf(jwt.getSubject());

        GameResponse response = gameService.start(roomId, accountId);

        // 그림판 이전 그림 지우기
        messagingTemplate.convertAndSend(
                "/topic/chat/rooms/" + roomId + "/drawing",
                new DrawEvent("CLEAR", null)
        );

        messagingTemplate.convertAndSend(
                "/topic/chat/rooms/" + roomId + "/game",
                new GameEvent("STARTED")
        );

        return response;
    }

}
