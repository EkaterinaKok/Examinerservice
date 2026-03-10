package pro.sky.java.course2.examinerservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.service.QuestionService;

import java.util.Set;

@RestController
@RequestMapping("/exam/java")
public class JavaQuestionController {
    private final QuestionService questionService;

    @Autowired
    public JavaQuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    // POST /exam/java/add
    @PostMapping("/add")
    public ResponseEntity<Question> addQuestion(
            @RequestParam String question,
            @RequestParam String answer) {
        Question addedQuestion = questionService.addQuestion(question, answer);
        return ResponseEntity.ok(addedQuestion);
    }

    // DELETE /exam/java/remove
    @DeleteMapping("/remove")
    public ResponseEntity<Question> removeQuestion(
            @RequestParam String question,
            @RequestParam String answer) {
        Question removedQuestion = questionService.removeQuestion(question, answer);
        if (removedQuestion == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(removedQuestion);
    }

    // GET /exam/java
    @GetMapping
    public ResponseEntity<Set<Question>> getAllQuestions() {
        Set<Question> questions = questionService.getAllQuestions();
        return ResponseEntity.ok(questions);
    }
}
