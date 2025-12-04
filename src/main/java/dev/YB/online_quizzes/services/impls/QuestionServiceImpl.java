package dev.YB.online_quizzes.services.impls;

import dev.YB.online_quizzes.dto.QuestionDto;
import dev.YB.online_quizzes.entities.Question;
import dev.YB.online_quizzes.mapper.QuestionMapper;
import dev.YB.online_quizzes.repositories.QuestionRepository;
import dev.YB.online_quizzes.repositories.QuizRepository;
import dev.YB.online_quizzes.services.QuestionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionMapper questionMapper;
    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    @Override
    public List<QuestionDto> findAll() {
        return questionMapper.toDtos(questionRepository.findAll());
    }

    @Override
    public QuestionDto findById(Long id) {
        return questionMapper.toDto(questionRepository.findById(id).orElse(null));
    }

    @Override
    public QuestionDto add(QuestionDto dto) {
        return save(dto);
    }

    @Override
    public QuestionDto modify(Long id, QuestionDto dto) {
        if (!id.equals(dto.getId())) {
            throw new IllegalArgumentException("Id does not match");
        }

        if (!questionRepository.existsById(id)) {
            throw new EntityNotFoundException("Question with id " + id + " not found");
        }

        return save(dto);
    }

    @Override
    public void removeById(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new EntityNotFoundException("Question with id " + id + " not found");
        }

        questionRepository.deleteById(id);
    }

    private QuestionDto save(QuestionDto dto) {
        var questionEntity = questionMapper.toEntity(dto);

        var quiz = quizRepository.findById(dto.getQuizId())
                .orElseThrow(() -> new EntityNotFoundException("Quiz with id " + dto.getQuizId() + " not found"));

        questionEntity.setQuiz(quiz);

        var savedQuestion = questionRepository.save(questionEntity);
        return questionMapper.toDto(savedQuestion);
    }

    @Override
    public List<Question> findByQuizId(Long quizId) {
        return questionRepository.findByQuizId(quizId);
    }
}
