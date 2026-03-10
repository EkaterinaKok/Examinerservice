package pro.sky.java.course2.examinerservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.service.ExaminerServiceImpl;
import pro.sky.java.course2.examinerservice.service.QuestionService;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExaminerServiceImplTest {

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private ExaminerServiceImpl examinerService;

    private List<Question> mockQuestions;

    @BeforeEach
    public void setUp() {
        // Создаём тестовые вопросы
        mockQuestions = Arrays.asList(
                (new Question("Q1", "A1")),
                new Question("Q2", "A2"),
                new Question("Q3", "A3")
        );
    }

    @Test
    @DisplayName("Тест: успешный выбор 2 вопросов из 3")
    public void testGetQuestions_Success() {
        // arrange
        Set<Question> questionSet = new HashSet<>(mockQuestions);
        when(questionService.getAllQuestions()).thenReturn(questionSet);
        when(questionService.getRandomQuestion())
                .thenReturn(mockQuestions.get(0))
                .thenReturn(mockQuestions.get(1));

        // act
        List<Question> result = examinerService.getQuestions(2);

        // assert
        assertNotNull(result);
        assertEquals(2, result.size());
        Set<Question> uniqueQuestions = new HashSet<>(result);
        assertEquals(2, uniqueQuestions.size()); // все вопросы уникальны

        // Проверка количества вызовов
        verify(questionService, times(1)).getAllQuestions();
        verify(questionService, times(2)).getRandomQuestion();
    }

    @Test
    @DisplayName("Тест: amount = 0 возвращает пустой список")
    public void testGetQuestions_ZeroAmount() {
        // arrange
        Set<Question> someQuestions = new HashSet<>(Arrays.asList
                (mockQuestions.get(0), mockQuestions.get(1))
        );
        when(questionService.getAllQuestions()).thenReturn(someQuestions);

        // act
        List<Question> result = examinerService.getQuestions(0);

        // assert
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Тест: отрицательный amount вызывает исключение BAD_REQUEST")
    public void testGetQuestions_NegativeAmount() {
        // act & assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> examinerService.getQuestions(-1)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertTrue(exception.getMessage().contains("Amount cannot be negative"));
    }

    @Test
    @DisplayName("Тест: пустая коллекция вопросов вызывает исключение")
    public void testGetQuestions_EmptyCollection() {
        // arrange
        when(questionService.getAllQuestions()).thenReturn(new HashSet<>());

        // act & assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> examinerService.getQuestions(1)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertTrue(exception.getMessage().contains("Requested amount exceeds available questions"));
    }

    @Test
    @DisplayName("Тест: получение всех вопросов, когда их ровно столько, сколько запрошено")
    public void testGetQuestions_ExactAmount() {
        // arrange
        Set<Question> threeQuestions = new HashSet<>(mockQuestions);
        when(questionService.getAllQuestions()).thenReturn(threeQuestions);

        // Настраиваем последовательность случайных вопросов
        when(questionService.getRandomQuestion())
                .thenReturn(mockQuestions.get(0))
                .thenReturn(mockQuestions.get(1))
                .thenReturn(mockQuestions.get(2));

        // act
        List<Question> result = examinerService.getQuestions(3);

        // assert
        assertEquals(3, result.size());
        Set<Question> uniqueQuestions = new HashSet<>(result);
        assertEquals(3, uniqueQuestions.size()); // все вопросы уникальны
        assertTrue(result.containsAll(mockQuestions)); // все исходные вопросы присутствуют
    }

    @Test
    @DisplayName("Тест: amount превышает количество доступных вопросов — BAD_REQUEST")
public void testGetQuestions_AmountExceedsAvailable() {
        // arrange
        Set<Question> twoQuestions = new HashSet<>(Arrays.asList(
                new Question("Q1", "A1"),
                new Question("Q2", "A2")
        ));
        when(questionService.getAllQuestions()).thenReturn(twoQuestions);

        // act & assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> examinerService.getQuestions(3)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertTrue(exception.getMessage().contains("Requested amount exceeds available questions"));
    }

    @Test
    @DisplayName("Тест: защита от бесконечного цикла — не удаётся собрать уникальные вопросы")
public void testGetQuestions_InsufficientUniqueQuestionsDueToDuplicates() {
        // arrange
        // Создаём вопросы и сохраняем ссылки на них
        Question q1 = new Question("Q1", "A1");
        Question q2 = new Question("Q2", "A2");
        Question q3 = new Question("Q3", "A3");

        Set<Question> threeQuestions = new HashSet<>(Arrays.asList(q1, q2, q3));
        when(questionService.getAllQuestions()).thenReturn(threeQuestions);

        // Симулируем ситуацию: getRandomQuestion() постоянно возвращает один и тот же вопрос (q1)
        when(questionService.getRandomQuestion())
                .thenReturn(q1) // используем тот же экземпляр
                .thenReturn(q1)
                .thenReturn(q1);

        // act & assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> examinerService.getQuestions(3)
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
        assertTrue(exception.getMessage().contains("Failed to select required number"));
    }
}