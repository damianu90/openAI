package com.duzieblo.tatramountainsquiz;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.ResponseFormat;
import org.springframework.stereotype.Component;


@Component
public class OpenAIQuizClient {

    private final String jsonSchemat;

    private final ChatClient chatClient;

    public OpenAIQuizClient(ChatClient.Builder clientBuilder) {
        this.chatClient = clientBuilder.build();

        jsonSchemat = """
                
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
    }

    public String generateQuestions(int numberQuestions) {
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

}
