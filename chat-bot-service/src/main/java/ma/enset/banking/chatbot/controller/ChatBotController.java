package ma.enset.banking.chatbot.controller;

import lombok.RequiredArgsConstructor;
import ma.enset.banking.chatbot.dtos.ChatRequestDTO;
import ma.enset.banking.chatbot.dtos.ChatResponseDTO;
import ma.enset.banking.chatbot.service.ChatBotService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatBotController {

    private final ChatBotService chatBotService;

    @PostMapping("/ask")
    public ResponseEntity<ChatResponseDTO> askPost(@RequestBody ChatRequestDTO request) {
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            throw new IllegalArgumentException("La question ne peut pas être vide.");
        }
        String answer = chatBotService.ask(request.getQuestion());
        return ResponseEntity.ok(ChatResponseDTO.builder()
                .question(request.getQuestion())
                .answer(answer)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/ask")
    public ResponseEntity<ChatResponseDTO> askGet(@RequestParam String question) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("La question ne peut pas être vide.");
        }
        String answer = chatBotService.ask(question);
        return ResponseEntity.ok(ChatResponseDTO.builder()
                .question(question)
                .answer(answer)
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/tools")
    public ResponseEntity<List<Map<String, String>>> listMcpTools() {
        return ResponseEntity.ok(chatBotService.getAvailableTools());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "timestamp", Instant.now().toString(),
                        "status", HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "error", ex.getMessage() != null ? ex.getMessage() : "Erreur lors de l'appel à l'assistant IA"
                ));
    }
}
