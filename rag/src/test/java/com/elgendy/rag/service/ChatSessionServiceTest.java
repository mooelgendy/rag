package com.elgendy.rag.service;

import com.elgendy.rag.domain.ChatSession;
import com.elgendy.rag.dto.ChatSessionDtos;
import com.elgendy.rag.repository.ChatSessionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChatSessionServiceTest {

    private final ChatSessionRepository repository = mock(ChatSessionRepository.class);
    private final ChatSessionService service = new ChatSessionService(repository);

    @Test
    void createSession_usesDefaultTitleWhenMissing() {
        ChatSessionDtos.CreateSessionRequest request =
                new ChatSessionDtos.CreateSessionRequest("user-1", null);

        when(repository.save(any(ChatSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ChatSession session = service.createSession(request);

        ArgumentCaptor<ChatSession> captor = ArgumentCaptor.forClass(ChatSession.class);
        verify(repository).save(captor.capture());

        assertThat(session.getTitle()).isEqualTo("New chat");
        assertThat(captor.getValue().getUserId()).isEqualTo("user-1");
    }
}


