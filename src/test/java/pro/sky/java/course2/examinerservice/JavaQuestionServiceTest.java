package pro.sky.java.course2.examinerservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.service.JavaQuestionService;


import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class JavaQuestionServiceTest {
    private JavaQuestionService questionService;

    @BeforeEach
    public void setUp() {
        questionService = new JavaQuestionService();
    }

    @Test
    public void testAddQuestion_StringParams() {
        Question question = questionService.addQuestion("Q1", "A1");
        assertNotNull(question);
        assertEquals("Q1", question.getQuestion());
        assertEquals("A1", question.getAnswer());
    }

    @Test
    public void testAddQuestion_QuestionObject() {
        Question input = new Question("Q2", "A2");
        Question result = questionService.addQuestion(input);
        assertEquals(input, result);
    }

    @Test
    public void testRemoveQuestion_StringParams() {
        questionService.addQuestion("Q3", "A3");
        Question removed = questionService.removeQuestion("Q3", "A3");
        assertNotNull(removed);
        assertTrue(questionService.getAllQuestions().isEmpty());
    }

    @Test
    public void testRemoveQuestion_QuestionObject() {
        Question q = new Question("Q4", "A4");
        questionService.addQuestion(q);
        Question removed = questionService.removeQuestion(q);
        assertNotNull(removed);
        assertTrue(questionService.getAllQuestions().isEmpty());
    }

    @Test
    public void testGetAllQuestions_Empty() {
        Set<Question> questions = questionService.getAllQuestions();
        assertTrue(questions.isEmpty());
    }

    @Test
    public void testGetRandomQuestion_NotEmpty() {
        questionService.addQuestion("Q5", "A5");
        Question random = questionService.getRandomQuestion();
        assertNotNull(random);
    }

    @Test
    public void testGetRandomQuestion_Empty() {
        Question random = questionService.getRandomQuestion();
        assertNull(random);
    }

    @Test
    public void testDuplicateQuestionNotAdded() {
        questionService.addQuestion("Duplicate", "Answer");
        int sizeBefore = questionService.getAllQuestions().size();
        questionService.addQuestion("Duplicate", "Answer");
        assertEquals(sizeBefore, questionService.getAllQuestions().size());
    }

    @Test
    public void testAddNullQuestion() {
        assertThrows(IllegalArgumentException.class, () -> {
            questionService.addQuestion((String) null, "answer");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            questionService.addQuestion("question", null);
        });
    }

    @Test
    public void testAddNullQuestionObject() {
        assertThrows(IllegalArgumentException.class, () -> {
            questionService.addQuestion((Question) null);
        });
    }

    @Test
    public void testAddDuplicateQuestionIgnored() {
        // arrange
        questionService.addQuestion("Q1", "A1");
        int initialSize = questionService.getAllQuestions().size();

        // act
        Question result = questionService.addQuestion("Q1", "A1");

        // assert
        assertEquals(initialSize, questionService.getAllQuestions().size());
        assertNull(result); // или проверить, что результат не добавлен в коллекцию
    }

    @Test
    public void testRemoveNonExistentQuestion() {
        Question removed = questionService.removeQuestion("NonExistent", "Answer");
        assertNull(removed);
    }
}
