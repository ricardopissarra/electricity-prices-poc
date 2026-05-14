package com.rpissarra.electricitypricespoc.model;

public record SendMessageRequest(
        String chat_id,
        String text,
        String parse_mode
) {}