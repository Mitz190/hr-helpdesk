package com.hrhelpdesk.llm;

import java.util.List;

/**
 * The rest of the app only knows this interface, so swapping Gemini for another
 * model is one new class.
 */
public interface LlmClient {
	String chat(String systemPrompt, List<ChatMessage> messages) throws LlmException;
}