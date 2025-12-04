package dev.YB.online_quizzes.controllers;

import dev.YB.online_quizzes.dto.QuestionDto;
import dev.YB.online_quizzes.services.QuestionService;
import dev.YB.online_quizzes.services.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/questions")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionService questionService;
    private final QuizService quizService;

    // ✅ Lista e të gjitha pyetjeve
    @GetMapping("theQuestions")
    public String questions(Model model) {
        model.addAttribute("questions", questionService.findAll());
        return "/questions/theQuestions";
    }

    // ✅ Form për krijim pyetjeje
    @GetMapping("/new")
    public String createQuestion(@RequestParam(value = "quizId", required = false) Long quizId, Model model) {
        QuestionDto questionDto = new QuestionDto();
        questionDto.setQuizId(quizId);
        model.addAttribute("questionDto", questionDto);
        model.addAttribute("quizzes", quizService.findAll());
        return "questions/newQuestion";
    }

    // ✅ Ruajtja e pyetjes së re
    @PostMapping("/new")
    public String addQuestion(@Valid @ModelAttribute("questionDto") QuestionDto questionDto,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "questions/newQuestion";
        }

        QuestionDto saved = questionService.add(questionDto);
        redirectAttributes.addFlashAttribute("success", "Question successfully created!");


        return "redirect:/questions/theQuestions";
    }

    // ✅ Form për editim të pyetjes
    @GetMapping("/{id}/edit")
    public String editQuestion(@PathVariable Long id, Model model) {
        QuestionDto question = questionService.findById(id);
        model.addAttribute("questionDto", question);
        return "questions/editQuestion";
    }

    // ✅ Modifikimi i pyetjes
    @PostMapping("/{id}/edit")
    public String modifyQuestion(@PathVariable Long id,
                                 @Valid @ModelAttribute("questionDto") QuestionDto questionDto,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please fix the errors in the form.");
            return "redirect:/editQuestion/" + id;
        }

        try {
            questionService.modify(id, questionDto);
            redirectAttributes.addFlashAttribute("success", "Question updated successfully!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/questions/" + id + "/edit";
        }

        return "redirect:/questions/theQuestions";
    }

    // ✅ Fshirje me GET (konfirmim)
    @GetMapping("/{id}/delete")
    public String deleteConfirmation(@PathVariable Long id, Model model) {
        QuestionDto question = questionService.findById(id);
        model.addAttribute("questionDto", question);
        return "questions/deleteQuestion";
    }

    // ✅ Fshirja e pyetjes
    @PostMapping("/{id}/delete")
    public String deleteQuestion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        questionService.removeById(id);
        redirectAttributes.addFlashAttribute("success", "Question deleted successfully!");
        return "redirect:/questions";
    }
}
