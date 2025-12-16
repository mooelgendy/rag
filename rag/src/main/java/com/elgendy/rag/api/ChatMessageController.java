package com.elgendy.rag.api;

import com.elgendy.rag.domain.ChatMessage;
import com.elgendy.rag.dto.ChatMessageDtos;
import com.elgendy.rag.service.ChatMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/messages")
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatMessageService messageService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessageDtos.ChatMessageResponse addMessage(
            @PathVariable("sessionId") UUID sessionId,
            @Valid @RequestBody ChatMessageDtos.CreateMessageRequest request) {
        ChatMessage message = messageService.addMessage(sessionId, request);
        return toResponse(message);
    }

    @GetMapping
    public Page<ChatMessageDtos.ChatMessageResponse> getMessages(
            @PathVariable("sessionId") UUID sessionId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        return messageService.getMessages(sessionId, page, size)
                .map(this::toResponse);
    }

    private ChatMessageDtos.ChatMessageResponse toResponse(ChatMessage message) {
        return ChatMessageDtos.ChatMessageResponse.builder()
                .id(message.getId())
                .sessionId(message.getSession().getId())
                .sender(message.getSender())
                .content(message.getContent())
                .context(message.getContext())
                .createdAt(message.getCreatedAt())
                .build();
    }
}


