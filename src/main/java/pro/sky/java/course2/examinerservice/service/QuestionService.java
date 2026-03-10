package pro.sky.java.course2.examinerservice.service;

import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Set;

public interface QuestionService {
    Question addQuestion(String question, String answer);
    Question addQuestion(Question question);
    Question removeQuestion(String question, String answer);
    Question removeQuestion(Question question);
    Set<Question> getAllQuestions();
    Question getRandomQuestion();
}





