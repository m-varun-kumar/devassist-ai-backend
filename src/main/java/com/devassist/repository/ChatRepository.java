package com.devassist.repository;

import com.devassist.model.ChatMessage;
import com.devassist.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ChatRepository extends JpaRepository<ChatMessage, Long> {

    Page<ChatMessage> findByUser(User user, Pageable pageable);

    void deleteByUser(User user);
    List<ChatMessage> findTop10ByUserOrderByCreatedAtAsc(User user);

}