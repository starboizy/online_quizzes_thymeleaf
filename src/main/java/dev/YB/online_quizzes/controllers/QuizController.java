package dev.YB.online_quizzes.controllers;

import dev.YB.online_quizzes.dto.ChoiceDto;
import dev.YB.online_quizzes.dto.QuestionDto;
import dev.YB.online_quizzes.dto.QuizDto;
import dev.YB.online_quizzes.dto.UserDto;
import dev.YB.online_quizzes.entities.Question;
import dev.YB.online_quizzes.mapper.QuestionMapper;
import dev.YB.online_quizzes.services.ChoiceService;
import dev.YB.online_quizzes.services.QuestionService;
import dev.YB.online_quizzes.services.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;
    private final QuestionService questionService;
    private final ChoiceService choiceService;
    private final QuestionMapper questionMapper;

    // ✅ Shfaq të gjithë kuizet
    @GetMapping("/theQuizzes")
    public String quizzes(Model model) {
        model.addAttribute("quizzes", quizService.findAll());
        return "quizzes/theQuizzes";
    }

    // ✅ Form për krijim kuizi
    @GetMapping("/newQuiz")
    public String createQuiz(Model model) {
        model.addAttribute("quizDto", new QuizDto());
        return "quizzes/newQuiz";
    }

    // ✅ Form për editim të një kuizi ekzistues
    @GetMapping("/{id}/edit")
    public String modifyQuiz(@PathVariable long id, Model model) {
        var quiz = quizService.findById(id);
        model.addAttribute("quizDto", quiz);
        return "quizzes/editQuiz";
    }

    // ✅ Ruajtja e një kuizi të ri
    @PostMapping("/newQuiz")
    public String addQuiz( @ModelAttribute("quizDto") QuizDto quizDto,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes,
                          @SessionAttribute("user") UserDto user) {
        quizDto.setCreatedBy(user.getId());
        if (quizDto.getCreatedAt() == null) {
            quizDto.setCreatedAt(LocalDate.now());
        }

        if (bindingResult.hasErrors()) {
            bindingResult.getAllErrors().forEach(System.out::println);
            return "quizzes/newQuiz";
        }


        quizService.add(quizDto);

        redirectAttributes.addFlashAttribute("success", "Quiz successfully created!");
        return "redirect:/quizzes/theQuizzes";
    }

    // ✅ Editimi i kuizit ekzistues
    @PostMapping("/{id}/edit")
    public String modifyQuiz(@PathVariable long id,
                             @Valid @ModelAttribute("quizDto") QuizDto quizDto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes,
                             @SessionAttribute("user") UserDto user) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please correct the form errors.");
            return "redirect:/quizzes/" + id + "/edit";
        }

        quizDto.setCreatedBy(user.getId()); // për siguri e mbulojmë createdBy
        try {
            quizService.modify(id, quizDto);
            redirectAttributes.addFlashAttribute("success", "Quiz updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update quiz: " + e.getMessage());
            return "redirect:/quizzes/" + id + "/edit";
        }

        return "redirect:/quizzes/theQuizzes";
    }

    // ✅ Konfirmim fshirjeje (me GET)
    @GetMapping("/{id}/delete")
    public String removeQuizConfirmation(@PathVariable long id, Model model) {
        var quiz = quizService.findById(id);
        model.addAttribute("quiz", quiz);
        return "quizzes/delete"; // duhet ta kesh këtë template për konfirmim
    }

    // ✅ Fshirje e kuizit (me POST)
    @PostMapping("/{id}/delete")
    public String removeQuiz(@PathVariable long id, RedirectAttributes redirectAttributes) {
        quizService.removeById(id);
        redirectAttributes.addFlashAttribute("success", "Quiz deleted successfully!");
        return "redirect:/quizzes/theQuizzes";
    }


    @GetMapping("/{id}/view")
    public String showQuizDetails(@PathVariable Long id, Model model) {
        QuizDto quiz = quizService.findById(id);
        List<Question> questionEntities = questionService.findByQuizId(id);
        List<QuestionDto> questions = questionEntities.stream()
                .map(questionMapper::toDto)
                .toList();

        List<ChoiceDto> allChoices = choiceService.findAll();

        // Krijo një Map me ID e pyetjeve si key dhe listën e choices si value
        Map<Long, List<ChoiceDto>> choicesMap = new HashMap<>();
        for (QuestionDto question : questions) {
            List<ChoiceDto> questionChoices = allChoices.stream()
                    .filter(c -> c.getQuestionId().equals(question.getId()))
                    .toList();
            choicesMap.put(question.getId(), questionChoices);
        }

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("choicesMap", choicesMap);

        return "quizzes/quizDetail";
    }

    @GetMapping("/{id}/start")
    public String startQuiz(@PathVariable Long id, Model model) {
        QuizDto quiz = quizService.findById(id);
        List<QuestionDto> questions = questionService.findByQuizId(id).stream()
                .map(questionMapper::toDto)
                .toList();

        List<ChoiceDto> allChoices = choiceService.findAll();

        Map<Long, List<ChoiceDto>> choicesMap = new HashMap<>();
        for (QuestionDto question : questions) {
            List<ChoiceDto> questionChoices = allChoices.stream()
                    .filter(c -> c.getQuestionId().equals(question.getId()))
                    .toList();
            choicesMap.put(question.getId(), questionChoices);
        }

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("choicesMap", choicesMap);

        return "quizzes/startQuiz";
    }

    @PostMapping("/{id}/submit")
    public String submitQuiz(@PathVariable Long id,
                             @RequestParam Map<String, String[]> answers,  // ndrysho String në String[]
                             RedirectAttributes redirectAttributes) {

        Map<Long, List<Long>> parsedAnswers = new HashMap<>();

        for (Map.Entry<String, String[]> entry : answers.entrySet()) {
            String key = entry.getKey(); // ex: answers[3]
            if (key.startsWith("answers[")) {
                Long questionId = Long.parseLong(key.substring(8, key.length() - 1));
                String[] values = entry.getValue();
                List<Long> choiceIds = new ArrayList<>();
                for (String val : values) {
                    if (!val.isBlank()) {
                        choiceIds.add(Long.parseLong(val.trim()));
                    }
                }
                parsedAnswers.put(questionId, choiceIds);
            }
        }
        // Tani parsedAnswers përmban të gjitha zgjedhjet e përdoruesit
        // Kontrollo ato ose ruaje në DB sipas nevojës

        redirectAttributes.addFlashAttribute("success", "Quiz submitted successfully!");
        return "redirect:/quizzes/theQuizzes";
    }



}
