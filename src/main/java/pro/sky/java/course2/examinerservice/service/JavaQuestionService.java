package pro.sky.java.course2.examinerservice.service;

import org.springframework.stereotype.Service;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Service
public class JavaQuestionService implements QuestionService {
    private final Set<Question> questions = new HashSet<>();
    private final Random random = new Random();

    @Override
    public Question addQuestion(String question, String answer) {
        if (question == null || answer == null) {
            throw new IllegalArgumentException("Question and answer cannot be null");
        }
        Question newQuestion = new Question(question, answer);
        if (questions.contains(newQuestion)) {
            return null; // или вернуть существующий вопрос
        }
        questions.add(newQuestion);
        return newQuestion;
    }

    @Override
    public Question addQuestion(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null");
        }
        questions.add(question);
        return question;
    }

    @Override
    public Question removeQuestion(String question, String answer) {
        Question toRemove = new Question(question, answer);
        if (questions.remove(toRemove)) {
            return toRemove;
        }
        return null;
    }

    @Override
    public Question removeQuestion(Question question) {
        if (questions.remove(question)) {
            return question;
        }
        return null;
    }

    @Override
    public Set<Question> getAllQuestions() {
        return new HashSet<>(questions);
    }

    @Override
    public Question getRandomQuestion() {
        if (questions.isEmpty()) {
            return null;
        }
        List<Question> questionList = new ArrayList<>(questions);
        int randomIndex = random.nextInt(questionList.size());
        return questionList.get(randomIndex);
    }
}
