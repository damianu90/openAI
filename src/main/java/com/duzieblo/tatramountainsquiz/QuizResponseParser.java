package com.duzieblo.tatramountainsquiz;

import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class QuizResponseParser {

    private final ObjectMapper objectMapper;

    public QuizResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<QuizQuestion> parse(String json) {

        try {

            JsonNode root = objectMapper.readTree(json);
            JsonNode questionsNode = root.path("questions");

            if (!questionsNode.isArray()) {
                throw new IllegalStateException("Niepoprawny format odpowiedzi");
            }

            List<QuizQuestion> result = new ArrayList<>();

            for (JsonNode node : questionsNode) {

                String question = node.path("question").asText();

                Map<String, String> answers = new HashMap<>();
                answers.put("a", node.path("a").asText());
                answers.put("b", node.path("b").asText());
                answers.put("c", node.path("c").asText());
                answers.put("d", node.path("d").asText());

                String correctAnswer = node.path("correct_answer").asText();

                result.add(new QuizQuestion(question, answers, correctAnswer));
            }

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Wystąpił błąd podczas parsowania odpowiedzi", e);
        }
    }
}
