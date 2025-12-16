package com.elgendy.rag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.time.OffsetDateTime;
import java.util.UUID;

public final class ChatSessionDtos {

    private ChatSessionDtos() {
    }

    @Value
    public static class CreateSessionRequest {
        @NotBlank
        @Size(max = 128)
        String userId;

        @Size(max = 255)
        String title;
    }

    @Value
    public static class RenameSessionRequest {
        @NotBlank
        @Size(max = 255)
        String title;
    }

    @Value
    public static class FavoriteSessionRequest {
        boolean favorite;
    }

    @Value
    @Builder
    public static class ChatSessionResponse {
        UUID id;
        String userId;
        String title;
        boolean favorite;
        OffsetDateTime createdAt;
        OffsetDateTime updatedAt;
        OffsetDateTime lastMessageAt;
    }
}


