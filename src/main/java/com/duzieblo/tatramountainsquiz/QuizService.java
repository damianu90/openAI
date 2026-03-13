package com.duzieblo.tatramountainsquiz;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizService {

    private final OpenAIQuizClient aiClient;
    private final QuizResponseParser parser;

    public QuizService(OpenAIQuizClient aiClient, QuizResponseParser parser) {
        this.aiClient = aiClient;
        this.parser = parser;
    }

    public List<QuizQuestion> generateQuiz(int numberQuestions) {

        if (numberQuestions <= 0 || numberQuestions > 20) {
            throw new IllegalArgumentException("Invalid number of questions");
        }

        String response = aiClient.generateQuestions(numberQuestions);

        return parser.parse(response);
    }
}
