package com.example.webframework.chat.controller;

import com.example.webframework.chat.dto.ChatMessageResponse;
import com.example.webframework.chat.dto.ChatRequest;
import com.example.webframework.chat.dto.ChatResponse;
import com.example.webframework.chat.service.ChatRoomService;
import com.example.webframework.game.dto.GameEvent;
import com.example.webframework.game.service.GameService;
import com.example.webframework.user.UserAccount;
import com.example.webframework.user.UserAccountRepository;
import com.example.webframework.user.UserAccountService;
import com.example.webframework.user.dto.AvatarResponse;
import com.example.webframework.user.dto.MeResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.Instant;

@Controller
@RequiredArgsConstructor
public class ChatController {

    // STOMP 주소 방별로 구분
    // 전송: /app/chat/rooms/{roomId}/send
    // 구독: /topic/chat/rooms/{roomId}

    private final ChatRoomService chatRoomService;
    private final SimpMessagingTemplate messagingTemplate;
    private final GameService gameService;

    @MessageMapping("/chat/rooms/{roomId}/send")
    public void send(@DestinationVariable("roomId") Long roomId , @Valid ChatRequest request, Principal principal) {
        JwtAuthenticationToken authentication = (JwtAuthenticationToken) principal;
        Jwt jwt = authentication.getToken();

        Long accountId = Long.valueOf(jwt.getSubject());

        ChatMessageResponse response = chatRoomService.save(roomId, accountId, request);

        messagingTemplate.convertAndSend(
                "/topic/chat/rooms/" + roomId, response
        );

        boolean finished = gameService.checkAnswer(roomId, accountId, response.nickname(), response.content());

        if (finished) {
            messagingTemplate.convertAndSend(
                    "/topic/chat/rooms/" + roomId + "/game",
                    new GameEvent("FINISHED")
            );
        }
    }

}
