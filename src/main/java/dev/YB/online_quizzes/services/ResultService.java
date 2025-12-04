package dev.YB.online_quizzes.services;

import dev.YB.online_quizzes.dto.ResultDto;
import dev.YB.online_quizzes.entities.Question;

import java.util.List;
import java.util.Map;

public interface ResultService extends BaseService<ResultDto,Long>{
    ResultDto saveCalculatedResult(List<Question> questions, Map<Long, Long> userAnswers, Long quizId, Long userId);
    List<ResultDto> getResultsByUsername(String username);

}

