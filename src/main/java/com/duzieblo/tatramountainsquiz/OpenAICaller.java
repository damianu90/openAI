package com.duzieblo.tatramountainsquiz;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.ResponseFormat;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class OpenAICaller {

    String jsonSchemat = """
            
            		{
                            				"type": "object",
                            				"properties": {
                            					"questions": {
                            						"type": "array",
                            						"items": {
                            							"type": "object",
                            							"properties": {
                            								"question": {
                            									"type": "string"
                            								},
                            								"a": {
                            								   "type": "string"
                            								},
                            								"b": {
                            								   "type": "string"
                            								},
                            								"c": {
                            								   "type": "string"
                            								},
                            								"d": {
                            								   "type": "string"
                            								},
                            								"correct_answer": {
                                                                "type": "string",
                                                                "description": "Litera poprawnej odpowiedzi",
                                                                "enum": ["a", "b", "c", "d"]
                                                            }
                            							},
                            							"required": [
                            								"question",
                            								"a",
                            								"b",
                            								"c",
                            								"d",
                            								"correct_answer"
                            							],
                            							"additionalProperties": false
                            						}
                            					}
                            				},
                            				"required": [
                            					"questions"
                            				],
                            				"additionalProperties": false
                            			}
            """;

    private final ChatClient chatClient;

    public OpenAICaller(ChatClient.Builder clientBuilder) {
        this.chatClient = clientBuilder.build();
    }

    private String callAPI(int numberQuestions) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .responseFormat(ResponseFormat.builder()
                        .jsonSchema(jsonSchemat)
                        .type(ResponseFormat.Type.JSON_SCHEMA)
                        .build())
                .build();

        String responseContent = chatClient.prompt()
                .options(options)
                .user("Wygeneruj " + numberQuestions + " pytań")
                .system("Jesteś sztuczną inteligencją. Wygeneruj dla użytkownika tyle quizowych pytań, ile będzie chciał użytkownik z tematyki topografii Tatrzańskiej. Do wyboru są cztery odpowiedzi, z czego jedna odpowiedź jest poprawna. Postaraj się, aby to były pytania na poziomie zaawansowanym.")
                .call()
                .content();

        return responseContent;
    }

    private List<QuizQuestion> parseJson(String responseContentJson) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(responseContentJson);
        root = root.get("questions");

        List<QuizQuestion> questions = new ArrayList<>();

        for (JsonNode node : root) {

            String question = node.get("question").asText();

            Map<String, String> answers = new HashMap();
            answers.put("a", node.get("a").asText());
            answers.put("b", node.get("b").asText());
            answers.put("c", node.get("c").asText());
            answers.put("d", node.get("d").asText());

            String correctAnswer = node.get("correct_answer").asText();

            QuizQuestion quizQuestion = new QuizQuestion(question, answers, correctAnswer);
            questions.add(quizQuestion);
        }

        return questions;
    }

    public List<QuizQuestion> generateQuiz(int numberQuestions) throws JsonProcessingException {
        String responseContent = callAPI(numberQuestions);

        return parseJson(responseContent);
    }

}
