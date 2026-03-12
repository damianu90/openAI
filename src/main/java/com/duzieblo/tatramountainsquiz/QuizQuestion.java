package com.duzieblo.tatramountainsquiz;

import java.util.Map;

public record QuizQuestion(
        String question,
        Map<String, String> answers,
        String correctAnswer
) {}