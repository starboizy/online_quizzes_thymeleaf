package dev.YB.online_quizzes.services.impls;

import dev.YB.online_quizzes.dto.ChoiceDto;
import dev.YB.online_quizzes.entities.Question;
import dev.YB.online_quizzes.mapper.ChoiceMapper;
import dev.YB.online_quizzes.repositories.ChoiceRepository;
import dev.YB.online_quizzes.repositories.QuestionRepository;
import dev.YB.online_quizzes.services.ChoiceService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class ChoiceServiceImpl implements ChoiceService {
    private final ChoiceMapper choiceMapper;
    private final ChoiceRepository choiceRepository;
    private final QuestionRepository questionRepository;

    @Override
    public List<ChoiceDto> findAll() {
        return choiceMapper.toDtos(choiceRepository.findAll());
    }

    @Override
    public ChoiceDto findById(Long id) {
        return choiceRepository.findById(id)
                .map(choiceMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Choice with id " + id + " not found"));
    }

    @Override
    public ChoiceDto add(ChoiceDto model) {
        return save(model);
    }

    @Override
    public ChoiceDto modify(Long id, ChoiceDto model) {
        if (!id.equals(model.getId())) {
            throw new IllegalArgumentException("ID nuk përputhet");
        }

        var existing = choiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Choice me id " + id + " nuk u gjet"));

        // Përditëso vetëm fushat e nevojshme
        existing.setText(model.getText());
        existing.setCorrect(model.isCorrect());

        if (model.getQuestionId() != null) {
            Question question = questionRepository.findById(model.getQuestionId())
                    .orElseThrow(() -> new EntityNotFoundException("Question nuk u gjet"));
            existing.setQuestion(question);
        }

        return choiceMapper.toDto(choiceRepository.save(existing));
    }

    @Override
    public void removeById(Long id) {
        if (!choiceRepository.existsById(id)) {
            throw new EntityNotFoundException("Choice with id " + id + " not found");
        }

        choiceRepository.deleteById(id);
    }

    // ChoiceServiceImpl.java
    private ChoiceDto save(ChoiceDto model) {
        var entity = choiceMapper.toEntity(model);

        if (model.getQuestionId() != null) {
            Question question = questionRepository.findById(model.getQuestionId())
                    .orElseThrow(() -> new EntityNotFoundException("Question with id " + model.getQuestionId() + " not found"));
            entity.setQuestion(question);

            // Kufizimi për TRUE_FALSE: vetëm një zgjedhje e saktë
            if (question.getQuestionType() != null && question.getQuestionType().name().equals("TRUE_FALSE") && model.isCorrect()) {
                long correctChoices = choiceRepository.countByQuestionIdAndCorrectTrue(model.getQuestionId());
                if (correctChoices >= 1) { // Këtu shikohet nëse ka tashmë 1 përgjigje të saktë
                    throw new IllegalArgumentException("For True/False questions, only one correct answer is allowed.");
                }
            }
        }

        var saved = choiceRepository.save(entity);
        return choiceMapper.toDto(saved);
    }

}
