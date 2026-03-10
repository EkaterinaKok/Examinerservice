package pro.sky.java.course2.examinerservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.service.ExaminerService;

import java.util.List;

@RestController
@RequestMapping("/exam")
public class ExamController {
    private final ExaminerService examinerService;

    @Autowired
    public ExamController(ExaminerService examinerService) {
        this.examinerService = examinerService;
    }

    // Получить случайные вопросы: /exam/get/{amount}
    @GetMapping("/get/{amount}")
    public ResponseEntity<List<Question>> getQuestions(@PathVariable int amount) {
        List<Question> questions = examinerService.getQuestions(amount);
        return ResponseEntity.ok(questions);
    }
}
