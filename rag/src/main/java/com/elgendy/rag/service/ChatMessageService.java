package com.elgendy.rag.service;

import com.elgendy.rag.domain.ChatMessage;
import com.elgendy.rag.domain.ChatSession;
import com.elgendy.rag.dto.ChatMessageDtos;
import com.elgendy.rag.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatSessionService sessionService;

    @Transactional
    public ChatMessage addMessage(UUID sessionId, ChatMessageDtos.CreateMessageRequest request) {
        ChatSession session = sessionService.getSession(sessionId);

        ChatMessage message = ChatMessage.builder()
                .session(session)
                .sender(request.getSender())
                .content(request.getContent())
                .context(request.getContext())
                .build();

        ChatMessage saved = messageRepository.save(message);

        sessionService.updateLastMessageAt(sessionId, saved.getCreatedAt());
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<ChatMessage> getMessages(UUID sessionId, int page, int size) {
        ChatSession session = sessionService.getSession(sessionId);
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findBySessionOrderByCreatedAtAsc(session, pageable);
    }
}


