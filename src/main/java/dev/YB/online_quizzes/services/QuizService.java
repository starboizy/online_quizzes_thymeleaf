package dev.YB.online_quizzes.services;

import dev.YB.online_quizzes.dto.QuizDto;
import dev.YB.online_quizzes.dto.QuizResultDto;
import dev.YB.online_quizzes.dto.QuizSubmissionDto;

import java.util.List;

public interface QuizService extends BaseService<QuizDto, Long> {
    QuizResultDto evaluateSubmission(Long quizId, QuizSubmissionDto submission);

    List<QuizDto> getQuizzesByUserId(Long userId);
}
