package com.incidentreporter.service;

import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatClient;
import org.springframework.stereotype.Service;
import java.util.List;

import com.incidentreporter.util.IncidentCorpusLoader;

@Service
public class LLMService {

    private final OpenAiChatClient chatClient;
    private final IncidentCorpusLoader corpusLoader;

    public LLMService(OpenAiChatClient chatClient, IncidentCorpusLoader corpusLoader) {
        this.chatClient = chatClient;
        this.corpusLoader = corpusLoader;
    }

    public String analyzeIncident(String userIncident) {
        // Pick 3 examples
        List<IncidentCorpusLoader.IncidentExample> examples = corpusLoader.getExamples().subList(0, 3); // pick top 3 for now

        StringBuilder promptBuilder = new StringBuilder("""
            You are an expert IT support assistant. Use past incident examples to classify the input.

            Format:
            Category: <...>
            Severity: <Low|Medium|High>
            Resolution: <...>

            Examples:
            """);

        for (IncidentCorpusLoader.IncidentExample ex : examples) {
            promptBuilder.append(ex.toString()).append("\n");
        }

        promptBuilder.append("\nNow analyze the following:\nIncident: ").append(userIncident);

        Prompt prompt = new Prompt(new UserMessage(promptBuilder.toString()));
        ChatResponse response = chatClient.call(prompt);
        return response.getResult().getOutput().getContent();
    }
}
