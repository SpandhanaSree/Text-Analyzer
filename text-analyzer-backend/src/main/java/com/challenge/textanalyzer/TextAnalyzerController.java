package com.challenge.textanalyzer;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "https://text-analyzer-navy.vercel.app")
public class TextAnalyzerController {

    private final TextAnalyzer textAnalyzer;

    public TextAnalyzerController(TextAnalyzer textAnalyzer) {
        this.textAnalyzer = textAnalyzer;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(@RequestBody Map<String, Object> request) {

        String text = (String) request.get("text");

        if (text == null || text.trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Text is required"));
        }

        boolean excludeStopWords =
                Boolean.TRUE.equals(request.get("excludeStopWords"));

        return ResponseEntity.ok(
                textAnalyzer.analyze(text, excludeStopWords)
        );
    }
}
