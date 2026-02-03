package com.omaap.loganalyser.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class LogAnalysisService {

    private final ChatModel chatModel;

    // The starter automatically creates this bean from your yaml settings
    public LogAnalysisService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String processLogs(String rawLogs) {
        return chatModel.call("Identify errors in these logs: " + rawLogs);
    }
}
