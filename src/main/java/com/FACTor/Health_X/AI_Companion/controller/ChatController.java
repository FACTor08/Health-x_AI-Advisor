package com.FACTor.Health_X.AI_Companion.controller;

import com.FACTor.Health_X.AI_Companion.dto.ChatResponse;
import com.FACTor.Health_X.AI_Companion.dto.RequestDTO;
import com.FACTor.Health_X.AI_Companion.logic.ChatClientConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {
    private final ChatClientConfig chat;

    @PostMapping("/health-xai")
    @PreAuthorize("hasRole('Patient')")
    public ResponseEntity<ChatResponse> chatClient(@RequestBody RequestDTO requestDTO) {
        ChatResponse response = chat.userPrompt(requestDTO);
        return ResponseEntity.ok(response);
    }
}
