package dev.YB.online_quizzes.services.impls;

import dev.YB.online_quizzes.dto.*;
import dev.YB.online_quizzes.dto.*;
import dev.YB.online_quizzes.entities.Question;
import dev.YB.online_quizzes.entities.Quiz;
import dev.YB.online_quizzes.entities.User;
import dev.YB.online_quizzes.mapper.QuizMapper;
import dev.YB.online_quizzes.repositories.QuestionRepository;
import dev.YB.online_quizzes.repositories.QuizRepository;
import dev.YB.online_quizzes.services.QuizService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizMapper quizMapper;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final HttpSession session;

    @Override
    public List<QuizDto> findAll() {
        return quizMapper.toDtos(quizRepository.findAll());
    }

    @Override
    public QuizDto findById(Long id) {
        return quizMapper.toDto(quizRepository.findById(id).orElse(null));
    }

    @Override
    public QuizDto add(QuizDto model) {

        return save(model);
    }

    @Override
    public QuizDto modify(Long id, QuizDto quizDto) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        UserDto currentUser = (UserDto) session.getAttribute("user");

        if (currentUser != null) {
            User userEntity = new User();
            userEntity.setId(currentUser.getId());
            quiz.setTitle(quizDto.getTitle());
            quiz.setDescription(quizDto.getDescription());
            quiz.setCategory(quizDto.getCategory());
            quiz.setTimeLimit(quizDto.getTimeLimit());
            quiz.setCreatedAt(quizDto.getCreatedAt());
            quiz.setCreatedBy(userEntity);
            quizRepository.save(quiz);
            return quizMapper.toDto(quiz);
        } else {
            throw new RuntimeException("User not in session");
        }
    }

    @Override
    public void removeById(Long id) {
        List<Question> questions = questionRepository.findByQuizId(id);
        questionRepository.deleteAll(questions);
        quizRepository.deleteById(id);
    }

    private QuizDto save(QuizDto model) {
        Quiz quiz = quizMapper.toEntity(model);
        UserDto currentUserDto = (UserDto) session.getAttribute("user");
        if (currentUserDto != null) {
            User userEntity = new User();
            userEntity.setId(currentUserDto.getId());
            quiz.setCreatedBy(userEntity);
        }
        System.out.println("user: " + currentUserDto);
        Quiz savedQuiz = quizRepository.save(quiz);
        System.out.println(">>> SAVE METHOD CALLED FOR: " + model.getTitle());
        return quizMapper.toDto(savedQuiz);
    }

    @Override
    public QuizResultDto evaluateSubmission(Long quizId, QuizSubmissionDto submission) {
        QuizDto quiz = findById(quizId);

        int totalQuestions = quiz.getQuestions().size();
        int correctAnswers = 0;

        for (QuestionDto question : quiz.getQuestions()) {
            String submittedChoiceStr = submission.getAnswers().get(question.getId().toString());
            if (submittedChoiceStr == null) continue;

            try {
                Long submittedChoiceId = Long.parseLong(submittedChoiceStr);
                boolean isCorrect = question.getChoices().stream()
                        .anyMatch(choice -> choice.getId().equals(submittedChoiceId) && choice.isCorrect());

                if (isCorrect) {
                    correctAnswers++;
                }
            } catch (NumberFormatException ignored) {}
        }

        return new QuizResultDto(totalQuestions, correctAnswers);
    }

    @Override
    public List<QuizDto> getQuizzesByUserId(Long userId) {
        List<Quiz> quizzes = quizRepository.findByCreatedById(userId);
        return quizzes.stream()
                .map(quizMapper::toDto)
                .collect(Collectors.toList());
    }
}
