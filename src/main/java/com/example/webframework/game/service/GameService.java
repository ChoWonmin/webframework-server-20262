package com.example.webframework.game.service;

import com.example.webframework.chat.service.ChatRoomService;
import com.example.webframework.game.dto.GameResponse;
import com.example.webframework.game.dto.GameState;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class GameService {

    private static final List<String> WORLDS = List.of(
            "사과", "바나나", "자동차", "테슬라",
            "눈사람", "비행기", "코끼리", "다다익선"
    );

    private final ChatRoomService chatRoomService;

    // 방 ID -> 해당 방의 게임 상태
    private final ConcurrentHashMap<Long, GameState> games = new ConcurrentHashMap<>();

    public GameResponse start(Long roomId, Long accountId) {
        chatRoomService.checkSubsription(roomId, accountId);

        String word = WORLDS.get(
                ThreadLocalRandom.current().nextInt(WORLDS.size())
        );

        GameState game = new GameState(accountId, word, null, null);

        // 해당 방에 게임이 없을 때만 저장
        GameState previous = games.putIfAbsent(roomId, game);

        if (previous != null) {
            throw  new ResponseStatusException(
                    HttpStatus.CONFLICT, "이미 진행 중인 게임입니다."
            );
        }

        return toResponse(game, accountId);
    }

    public boolean checkAnswer(Long roomId, Long accountId, String nickname, String content) {
        GameState game = games.get(roomId);

        if (game == null || game.winnerId() != null) {
            return false;
        }
        if (game.drawerId().equals(accountId)) {
            return false;
        }

        if (!game.word().equals(content.strip())) { // 앞뒤 공백만 제거 후 비교
            return false;
        }

        GameState finished = new GameState(
                game.drawerId(), game.word(), accountId, nickname
        );

        return games.replace(roomId, game, finished); // replace()는 현재 값이 기존 game일 때만 교체.

    }

    public GameResponse getGame(Long roomId, Long accountId) {
        chatRoomService.checkSubsription(roomId, accountId);

        GameState game = games.get(roomId);

        if (game == null) {
            return new GameResponse(false, null, null,  null, null);
        }

        return toResponse(game, accountId);
    }

    public boolean canDraw(Long roomId, Long accountId) {
        GameState game = games.get(roomId);

        return game != null && game.winnerId() == null && game.drawerId().equals(accountId);
    }


    private GameResponse toResponse(GameState game, Long accountId) {
        boolean playing = game.winnerId() == null;
        boolean showWord = !playing || game.drawerId().equals(accountId);

        return new GameResponse(playing, game.drawerId(), showWord?game.word():null, game.winnerId(), game.winnerNickname());
    }

}
