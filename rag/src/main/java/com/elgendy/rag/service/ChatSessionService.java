package com.elgendy.rag.service;

import com.elgendy.rag.domain.ChatSession;
import com.elgendy.rag.dto.ChatSessionDtos;
import com.elgendy.rag.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final ChatSessionRepository sessionRepository;

    @Transactional
    public ChatSession createSession(ChatSessionDtos.CreateSessionRequest request) {
        String title = request.getTitle();
        if (title == null || title.isBlank()) {
            title = "New chat";
        }

        ChatSession session = ChatSession.builder()
                .userId(request.getUserId())
                .title(title)
                .favorite(false)
                .build();
        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public Page<ChatSession> listSessions(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return sessionRepository.findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public ChatSession getSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .filter(s -> s.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
    }

    @Transactional
    public ChatSession renameSession(UUID sessionId, String newTitle) {
        ChatSession session = getSession(sessionId);
        session.setTitle(newTitle);
        return sessionRepository.save(session);
    }

    @Transactional
    public ChatSession markFavorite(UUID sessionId, boolean favorite) {
        ChatSession session = getSession(sessionId);
        session.setFavorite(favorite);
        return sessionRepository.save(session);
    }

    @Transactional
    public void deleteSession(UUID sessionId) {
        ChatSession session = getSession(sessionId);
        session.setDeletedAt(OffsetDateTime.now());
        sessionRepository.save(session);
    }

    @Transactional
    public void updateLastMessageAt(UUID sessionId, OffsetDateTime when) {
        ChatSession session = getSession(sessionId);
        session.setLastMessageAt(when);
        sessionRepository.save(session);
    }
}


