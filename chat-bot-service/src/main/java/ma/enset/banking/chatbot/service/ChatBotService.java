package ma.enset.banking.chatbot.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class ChatBotService {

    private static final String SYSTEM_PROMPT = """
            Tu es un assistant bancaire intelligent spécialisé dans la consultation des bénéficiaires et des virements.
            Tu disposes d'outils MCP en lecture seule connectés aux microservices beneficiaire-service et virement-service.
            Utilise toujours les outils MCP disponibles pour répondre avec des données réelles et précises.
            Ne fais jamais de suppositions si une information n'est pas présente dans les résultats des outils.
            Réponds de manière claire, structurée et concise en français.
            """;

    private final ChatClient chatClient;
    private final ToolCallbackProvider toolCallbackProvider;

    public ChatBotService(ChatClient.Builder chatClientBuilder, ToolCallbackProvider toolCallbackProvider) {
        this.toolCallbackProvider = toolCallbackProvider;
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(toolCallbackProvider.getToolCallbacks())
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    public List<Map<String, String>> getAvailableTools() {
        return Arrays.stream(toolCallbackProvider.getToolCallbacks())
                .map(this::toToolInfo)
                .toList();
    }

    private Map<String, String> toToolInfo(ToolCallback callback) {
        return Map.of(
                "name", callback.getToolDefinition().name(),
                "description", callback.getToolDefinition().description()
        );
    }
}
