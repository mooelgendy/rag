package com.elgendy.rag.service;

import com.elgendy.rag.domain.ChatMessage;
import com.elgendy.rag.domain.ChatSession;
import com.elgendy.rag.dto.ChatMessageDtos;
import com.elgendy.rag.repository.ChatMessageRepository;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ChatMessageServiceTest {

    private final ChatMessageRepository messageRepository = mock(ChatMessageRepository.class);
    private final ChatSessionService sessionService = mock(ChatSessionService.class);
    private final ChatMessageService service = new ChatMessageService(messageRepository, sessionService);

    @Test
    void addMessage_savesMessageAndUpdatesLastMessageAt() {
        UUID sessionId = UUID.randomUUID();
        ChatSession session = new ChatSession();
        session.setId(sessionId);

        when(sessionService.getSession(sessionId)).thenReturn(session);
        when(messageRepository.save(any(ChatMessage.class)))
                .thenAnswer(invocation -> {
                    ChatMessage m = invocation.getArgument(0);
                    // simulate persistence assigning ID and timestamp
                    m.setId(UUID.randomUUID());
                    if (m.getCreatedAt() == null) {
                        m.setCreatedAt(OffsetDateTime.now());
                    }
                    return m;
                });

        ChatMessageDtos.CreateMessageRequest request =
                new ChatMessageDtos.CreateMessageRequest(ChatMessage.SenderType.USER, "hi", null);

        ChatMessage result = service.addMessage(sessionId, request);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getContent()).isEqualTo("hi");

        verify(sessionService).updateLastMessageAt(eq(sessionId), any(OffsetDateTime.class));
        verify(messageRepository).save(any(ChatMessage.class));
    }
}


