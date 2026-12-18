package com.hrhelpdesk.llm;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String role; // "user" or "model" (Gemini's naming)
    private final String text;

    public ChatMessage(String role, String text) {
        this.role = role;
        this.text = text;
    }

    public String getRole() { return role; }
    public String getText() { return text; }
}