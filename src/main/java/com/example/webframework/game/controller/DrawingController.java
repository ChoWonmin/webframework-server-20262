package com.example.webframework.game.controller;

import com.example.webframework.chat.service.ChatRoomService;
import com.example.webframework.game.dto.DrawEvent;
import com.example.webframework.game.dto.DrawLine;
import com.example.webframework.game.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class DrawingController {

    private final ChatRoomService chatRoomService;
    private final SimpMessagingTemplate messagingTemplate;
    private final GameService gameService;

    @MessageMapping("/chat/rooms/{roomId}/draw")
    public void draw(
            @DestinationVariable("roomId") Long roomId,
            @Valid DrawLine drawLine,
            Principal principal
    ) {
        Long accountId = Long.valueOf((principal.getName()));

        chatRoomService.checkSubsription(roomId, accountId);

        if (!gameService.canDraw(roomId, accountId)) {
            return;
        }

        messagingTemplate.convertAndSend(
                "/topic/chat/rooms/" + roomId + "/drawing",
                new DrawEvent("DRAW", drawLine)
        );
    }

    @MessageMapping("/chat/rooms/{roomId}/clear")
    public void clear(
        @DestinationVariable("roomId") Long roomId, Principal principal
    ) {
        Long accountId = Long.valueOf((principal.getName()));

        chatRoomService.checkSubsription(roomId, accountId);

        if (!gameService.canDraw(roomId, accountId)) {
            return;
        }

        messagingTemplate.convertAndSend(
                "/topic/chat/rooms/" + roomId + "/drawing",
                new DrawEvent("CLEAR", null)
        );
    }

}
