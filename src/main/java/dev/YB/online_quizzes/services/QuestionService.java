package dev.YB.online_quizzes.services;

import dev.YB.online_quizzes.dto.QuestionDto;
import dev.YB.online_quizzes.entities.Question;

import java.util.List;

public interface QuestionService extends BaseService<QuestionDto, Long> {
    List<Question> findByQuizId(Long quizId);
}
