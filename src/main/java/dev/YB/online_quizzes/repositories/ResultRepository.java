package dev.YB.online_quizzes.repositories;

import dev.YB.online_quizzes.entities.Result;
import dev.YB.online_quizzes.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultRepository  extends JpaRepository<Result, Long> {

    @Override
    Optional<Result> findById(Long id);

    List<Result> findByUser(User user);

//    Optional<Result> findByQuiz(Quiz quiz);

}

