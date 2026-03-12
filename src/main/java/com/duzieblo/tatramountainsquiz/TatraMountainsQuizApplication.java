package com.duzieblo.tatramountainsquiz;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@SpringBootApplication
public class TatraMountainsQuizApplication implements CommandLineRunner {

    private final OpenAICaller openAICaller;

    public TatraMountainsQuizApplication(OpenAICaller openAICaller) {
        this.openAICaller = openAICaller;
    }

    public static void main(String[] args) {
        SpringApplication.run(TatraMountainsQuizApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Witaj w aplikacji 'Quiz Tatrzański'");

        Scanner scanner = new Scanner(System.in);

        System.out.println("Podaj liczbę pytań, na które chcesz odpowiadać. Maksymalna liczba pytań to 10.");
        byte numberQuestions = scanner.nextByte();


        List<QuizQuestion> questions = openAICaller.generateQuiz(numberQuestions);
        List<QuizQuestion> incorrectQuestions = new ArrayList<>();

        boolean[] anwers = new boolean[numberQuestions];
        int currentQuestion = 0;

        for (QuizQuestion q : questions) {
            System.out.println(q.question());
            System.out.println();

            q.answers().forEach((key, value) ->
                    System.out.println(key.toUpperCase() + ": " + value));

            System.out.println();
            System.out.println("Wybierz jedną prawidłową odpowiedź (A-D)");
            String answer = scanner.next();

            if (!q.correctAnswer().equalsIgnoreCase(answer)) {
                incorrectQuestions.add(q);
            }
        }

        int numberOfIncorrectAnswers = incorrectQuestions.size();

        System.out.println("\n\n");
        System.out.println("Twój wynik testu to: " + (questions.size()-numberOfIncorrectAnswers) + "/" + questions.size());

        System.out.println("\n\n");
        System.out.println("Pytania, na które udzieliłeś błędną odpowiedź:");
        System.out.println();

        for (QuizQuestion incorrectQuestion : incorrectQuestions) {

            System.out.println(incorrectQuestion.question());
            System.out.println();

            incorrectQuestion.answers().forEach((key, value) ->
                    System.out.println(key.toUpperCase() + ": " + value));

            System.out.println();
            System.out.println("Poprawna odpowiedź to: " + incorrectQuestion.answers().get(incorrectQuestion.correctAnswer()));
        }
    }


}
