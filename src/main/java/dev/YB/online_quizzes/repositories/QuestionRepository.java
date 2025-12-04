package dev.YB.online_quizzes.repositories;

import dev.YB.online_quizzes.entities.Question;
import dev.YB.online_quizzes.enums.QuestionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    @Override
    Optional<Question> findById(Long id);

    Optional<Question> findByText(String text);

    Optional<Question> findByQuestionType(QuestionType questionType);

    List<Question> findByQuizId(Long quizId);
}
