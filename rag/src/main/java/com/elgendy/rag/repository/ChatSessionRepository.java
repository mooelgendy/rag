package com.elgendy.rag.repository;

import com.elgendy.rag.domain.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatSessionRepository extends JpaRepository<ChatSession, UUID> {

    Page<ChatSession> findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(String userId, Pageable pageable);

}


