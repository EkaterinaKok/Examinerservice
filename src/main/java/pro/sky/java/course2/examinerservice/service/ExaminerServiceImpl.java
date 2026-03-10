package pro.sky.java.course2.examinerservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Random;

@Service
public class ExaminerServiceImpl implements ExaminerService {
    private final QuestionService questionService;

    @Autowired
    public ExaminerServiceImpl(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Override
    public List<Question> getQuestions(int amount) {
        if (amount < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount cannot be negative"
            );
        }

        Set<Question> allQuestions = questionService.getAllQuestions();

        // Проверка: запрошено больше, чем есть в наличии
        if (amount > allQuestions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested amount exceeds available questions"
            );
        }

        if (amount == 0) {
            return new ArrayList<>();
        }

        Set<Question> selectedQuestions = new HashSet<>();
        Random random = new Random();
        int maxAttempts = amount * 10;
        int attempts = 0;

        while (selectedQuestions.size() < amount && attempts < maxAttempts) {
            Question randomQuestion = questionService.getRandomQuestion();
            if (randomQuestion != null) {
                selectedQuestions.add(randomQuestion);
            }
            attempts++;
        }

        // Если после всех попыток не набрали нужное количество уникальных вопросов
        if (selectedQuestions.size() < amount) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to select required number of unique questions"
            );
        }

        return new ArrayList<>(selectedQuestions);
    }
}
