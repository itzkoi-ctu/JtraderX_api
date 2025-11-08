package com.JTraderX.controller;

import com.JTraderX.response.ApiResponse;
import com.JTraderX.response.ChatbotMessageResponse;
import com.JTraderX.response.PromptBody;
import com.JTraderX.services.chatbot.ChatBotService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}/ai/chat")
@RequiredArgsConstructor
public class ChatBotController {
    private final ChatBotService chatBotService;

    @PostMapping()
    public ResponseEntity<ChatbotMessageResponse> getCoinDetails(@RequestBody PromptBody prompt) throws Exception {
        ChatbotMessageResponse response= chatBotService.getCoinDetails(prompt.getPrompt());


        return  new ResponseEntity<>(response, HttpStatus.OK);
    }
    @PostMapping("/simple")
    public ResponseEntity<ChatbotMessageResponse> simpleChatHandler(@RequestBody PromptBody prompt) throws Exception {
        String response= chatBotService.simpleChat(prompt.getPrompt());

        ChatbotMessageResponse rs = new ChatbotMessageResponse();
        rs.setMessage(response);
        return  new ResponseEntity<>(rs, HttpStatus.OK);
    }
}
