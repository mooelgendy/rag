package com.elgendy.rag.dto;

import com.elgendy.rag.domain.ChatMessage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.time.OffsetDateTime;
import java.util.UUID;

public final class ChatMessageDtos {

    private ChatMessageDtos() {
    }

    @Value
    public static class CreateMessageRequest {
        @NotNull
        ChatMessage.SenderType sender;

        @NotBlank
        @Size(max = 10_000)
        String content;

        /**
         * Optional serialized context (e.g. JSON with retrieved documents).
         */
        @Size(max = 50_000)
        String context;
    }

    @Value
    @Builder
    public static class ChatMessageResponse {
        UUID id;
        UUID sessionId;
        ChatMessage.SenderType sender;
        String content;
        String context;
        OffsetDateTime createdAt;
    }
}


