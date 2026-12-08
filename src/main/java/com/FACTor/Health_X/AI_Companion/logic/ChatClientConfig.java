package com.FACTor.Health_X.AI_Companion.logic;

import com.FACTor.Health_X.AI_Companion.dto.ChatResponse;
import com.FACTor.Health_X.AI_Companion.dto.RequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatClientConfig {
    @Value("classpath:/prompts/Prompt-Guide.st")
private Resource promptGuide;
private final ChatClient.Builder chatClient;
private final ChatMemory chatMemory;

    public ChatResponse userPrompt(RequestDTO dto) {
        String location = (dto.latitude() != null && dto.longitude() != null)
                ? dto.latitude() + "lat " + dto.longitude() + "long"
                : "Unknown";
        String allergies = (dto.allergies() == null || dto.allergies().isEmpty())
                ? "no allergies"
                : String.join(", " , dto.allergies());
        String chatId = (dto.chatId() == null || dto.chatId().isEmpty())
                ? UUID.randomUUID().toString()
                : dto.chatId();

        String reply = chatClient.build()
                .prompt()
                .system(s-> s.text(promptGuide)
                        .param("allergies", allergies)
                        .param("location", location))
                .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, chatId))
                .user(dto.prompt())
                .call()
                .content();
        return new ChatResponse(chatId,reply);
    }

}
