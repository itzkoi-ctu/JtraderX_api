package com.JTraderX.services.chatbot;

import com.JTraderX.response.ChatbotMessageResponse;

public interface ChatBotService {
    public ChatbotMessageResponse getCoinDetails(String prompt) throws Exception;

    public String simpleChat(String prompt);
}
