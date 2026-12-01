package com.g2kmedia.youpress.llm;

public interface LlmClient {
    String generate(String systemPrompt, String userText);
}
