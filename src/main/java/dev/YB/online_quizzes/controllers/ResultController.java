package dev.YB.online_quizzes.controllers;


import dev.YB.online_quizzes.dto.ResultDto;
import dev.YB.online_quizzes.dto.UserDto;
import dev.YB.online_quizzes.entities.Question;
import dev.YB.online_quizzes.mapper.QuestionMapper;
import dev.YB.online_quizzes.services.QuestionService;
import dev.YB.online_quizzes.services.ResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/results")
@RequiredArgsConstructor
public class ResultController {

    private final ResultService resultService;
    private final QuestionService questionService;
    private final QuestionMapper questionMapper;


    @PostMapping("/submit/{quizId}")
    public String submitQuizResults(
            @PathVariable Long quizId,
            @RequestParam Map<String, String> answers,   // ndryshuar në Map<String, String>
            @SessionAttribute("user") UserDto user,
            Model model) {

        List<Question> questions = questionService.findByQuizId(quizId);

        Map<Long, Long> userAnswers = new HashMap<>();
        for (Map.Entry<String, String> entry : answers.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith("answers[")) {
                Long questionId = Long.parseLong(key.substring(8, key.length() - 1));
                String value = entry.getValue();

                if (value != null && !value.isBlank()) {
                    userAnswers.put(questionId, Long.parseLong(value));
                }
            }
        }

        ResultDto resultDto = resultService.saveCalculatedResult(questions, userAnswers, quizId, user.getId());

        model.addAttribute("result", resultDto);

        return "results/result";
    }

}
