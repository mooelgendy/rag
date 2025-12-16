package com.elgendy.rag.api;

import com.elgendy.rag.domain.ChatSession;
import com.elgendy.rag.dto.ChatSessionDtos;
import com.elgendy.rag.service.ChatSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class ChatSessionController {

    private final ChatSessionService sessionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatSessionDtos.ChatSessionResponse createSession(
            @Valid @RequestBody ChatSessionDtos.CreateSessionRequest request) {
        ChatSession session = sessionService.createSession(request);
        return toResponse(session);
    }

    @GetMapping
    public Page<ChatSessionDtos.ChatSessionResponse> listSessions(
            @RequestParam("userId") String userId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        return sessionService.listSessions(userId, page, size)
                .map(this::toResponse);
    }

    @GetMapping("/{id}")
    public ChatSessionDtos.ChatSessionResponse getSession(@PathVariable("id") UUID id) {
        ChatSession session = sessionService.getSession(id);
        return toResponse(session);
    }

    @PatchMapping("/{id}/title")
    public ChatSessionDtos.ChatSessionResponse renameSession(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ChatSessionDtos.RenameSessionRequest request) {
        ChatSession session = sessionService.renameSession(id, request.getTitle());
        return toResponse(session);
    }

    @PatchMapping("/{id}/favorite")
    public ChatSessionDtos.ChatSessionResponse favoriteSession(
            @PathVariable("id") UUID id,
            @RequestBody ChatSessionDtos.FavoriteSessionRequest request) {
        ChatSession session = sessionService.markFavorite(id, request.isFavorite());
        return toResponse(session);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSession(@PathVariable("id") UUID id) {
        sessionService.deleteSession(id);
    }

    private ChatSessionDtos.ChatSessionResponse toResponse(ChatSession session) {
        return ChatSessionDtos.ChatSessionResponse.builder()
                .id(session.getId())
                .userId(session.getUserId())
                .title(session.getTitle())
                .favorite(session.isFavorite())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .lastMessageAt(session.getLastMessageAt())
                .build();
    }
}


