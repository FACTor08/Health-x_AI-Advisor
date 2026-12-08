package com.FACTor.Health_X.AI_Companion.dto;

import java.util.List;

public record RequestDTO(
        String chatId,
        Double latitude,
        Double longitude,
        String prompt,
        List<String> allergies
) {
}
