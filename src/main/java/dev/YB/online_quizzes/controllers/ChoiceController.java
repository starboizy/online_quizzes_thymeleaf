package dev.YB.online_quizzes.controllers;

import dev.YB.online_quizzes.dto.ChoiceDto;
import dev.YB.online_quizzes.dto.QuestionDto;
import dev.YB.online_quizzes.services.ChoiceService;
import dev.YB.online_quizzes.services.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/choices")
@RequiredArgsConstructor
public class ChoiceController {

    private final ChoiceService choiceService;
    private final QuestionService questionService;


    @GetMapping("/list")
    public String listChoices(Model model) {
        List<ChoiceDto> choices = choiceService.findAll();
        List<QuestionDto> questions = questionService.findAll();

        Map<Long, String> questionTexts = questions.stream()
                .collect(Collectors.toMap(QuestionDto::getId, QuestionDto::getText));

        model.addAttribute("choices", choices);
        model.addAttribute("questionTexts", questionTexts);

        return "choices/theChoices";
    }



    // Form për shtim të zgjedhjes së re (dropdown me pyetje)
    @GetMapping("/new")
    public String addChoice(@RequestParam(value="questionId", required = false) Long questionId, Model model) {
        ChoiceDto choiceDto = new ChoiceDto();
        choiceDto.setQuestionId(questionId);
        model.addAttribute("choiceDto", choiceDto);

        List<QuestionDto> questions = questionService.findAll();
        model.addAttribute("questions", questions);

        if (questionId != null) {
            QuestionDto questionDto = questionService.findById(questionId);
            model.addAttribute("question", questionDto);
        }

        return "choices/newChoices";
    }

    // POST për shtimin e zgjedhjes
    @PostMapping("/new")
    public String addChoice(@Valid @ModelAttribute("choiceDto") ChoiceDto choiceDto,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {

        if (bindingResult.hasErrors()) {
            // Në rast gabimi, rifilloj dropdown pyetjeve
            model.addAttribute("questions", questionService.findAll());
            return "choices/newChoices";
        }

        try {
            choiceService.add(choiceDto);
            redirectAttributes.addFlashAttribute("success", "Choice added successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            model.addAttribute("questions", questionService.findAll());
            return "choices/newChoices";
        }

        return "redirect:/choices/list?questionId=" + choiceDto.getQuestionId();
    }

    @GetMapping("/{id}/edit")
    public String editChoice(@PathVariable Long id, Model model) {
        ChoiceDto choiceDto = choiceService.findById(id);
        model.addAttribute("choiceDto", choiceDto);


        List<QuestionDto> questions = questionService.findAll();
        model.addAttribute("questions", questions);
        return "choices/editChoice";
    }

    @PostMapping("/{id}/edit")
    public String modifyChoice(@PathVariable Long id,
                               @Valid @ModelAttribute("choiceDto") ChoiceDto choiceDto,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("question", questionService.findById(choiceDto.getQuestionId()));
            return "choices/edit";
        }

        try {
            choiceService.modify(id, choiceDto);
            redirectAttributes.addFlashAttribute("success", "Choice updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/choices/list";
    }


    @GetMapping("/{id}/delete")
    public String confirmDelete(@PathVariable Long id, Model model) {
        ChoiceDto choice = choiceService.findById(id);
        model.addAttribute("choiceDto", choice);
        return "choices/deleteChoice"; // template konfirmimi
    }

    @PostMapping("/{id}/delete")
    public String removeChoice(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        ChoiceDto choice = choiceService.findById(id);
        Long questionId = choice.getQuestionId();

        choiceService.removeById(id);
        redirectAttributes.addFlashAttribute("success", "Choice deleted successfully!");

        return "redirect:/choices/list?questionId=" + questionId;
    }
}
