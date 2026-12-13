package com.example.webframework.game.dto;

// 서버에서 전달하는 이벤트
public record DrawEvent (
        String type, // Draw -> Line에 그릴 선을 담음 , CLEAR -> Line은 null
        DrawLine line
) {
}
