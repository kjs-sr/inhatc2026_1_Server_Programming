package com.svfinal.main.quiz;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.svfinal.main.user.SiteUser;
import com.svfinal.main.user.SiteUserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final SiteUserRepository siteUserRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public Quiz create(QuizCreateForm form, String userid) {
        SiteUser author = siteUserRepository.findByUserid(userid)
                .orElseThrow(() -> new IllegalArgumentException("사용자 정보를 찾을 수 없습니다."));

        Quiz quiz = null;

        switch (form.getQuizType()) {
            case "MULTIPLE":
                MultipleChoiceQuiz mq = new MultipleChoiceQuiz();
                List<String> validOptions = form.getOptions().stream()
                        .filter(opt -> opt != null && !opt.trim().isEmpty())
                        .collect(Collectors.toList());
                
                if (validOptions.size() < 2) {
                    throw new IllegalArgumentException("선택형 퀴즈는 최소 2개의 선택지가 필요합니다.");
                }
                
                mq.setOptions(validOptions);
                mq.setCorrectOptionIndex(form.getCorrectOptionIndex());
                quiz = mq;
                break;
                
            case "SHORT":
                ShortAnswerQuiz sq = new ShortAnswerQuiz();
                if (form.getCorrectAnswer() != null && !form.getCorrectAnswer().trim().isEmpty()) {
                    List<String> answerList = Arrays.stream(form.getCorrectAnswer().split(","))
                            .map(String::trim) 
                            .filter(s -> !s.isEmpty())
                            .collect(Collectors.toList());
                    sq.setCorrectAnswers(answerList);
                }
                quiz = sq;
                break;
                
            case "OX":
                OxQuiz oq = new OxQuiz();
                oq.setTrue(form.getAnswerOx() != null ? form.getAnswerOx() : false);
                quiz = oq;
                break;
        }

        if (quiz != null) {
            quiz.setContent(form.getContent());
            quiz.setKeyword(form.getKeyword());
            quiz.setHidden(form.isHidden());
            quiz.setCreateBy(author);
            quiz.setCreateDate(LocalDateTime.now());
            return quizRepository.save(quiz);
        }
        return null;
    }

    public Quiz getQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 퀴즈를 찾을 수 없습니다."));
    }

    public void modify(Quiz quiz, QuizCreateForm form) {
        quiz.setContent(form.getContent());
        quiz.setKeyword(form.getKeyword());
        quiz.setHidden(form.isHidden());

        if (quiz instanceof MultipleChoiceQuiz) {
            MultipleChoiceQuiz mq = (MultipleChoiceQuiz) quiz;
            List<String> validOptions = form.getOptions().stream()
                    .filter(opt -> opt != null && !opt.trim().isEmpty())
                    .collect(Collectors.toList());
            
            if (validOptions.size() < 2) {
                throw new IllegalArgumentException("선택형 퀴즈는 최소 2개의 선택지가 필요합니다.");
            }
            
            mq.setOptions(validOptions);
            mq.setCorrectOptionIndex(form.getCorrectOptionIndex());
        } else if (quiz instanceof ShortAnswerQuiz) {
            ShortAnswerQuiz sq = (ShortAnswerQuiz) quiz;
            if (form.getCorrectAnswer() != null && !form.getCorrectAnswer().trim().isEmpty()) {
                List<String> answerList = Arrays.stream(form.getCorrectAnswer().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
                sq.setCorrectAnswers(answerList);
            }
        } else if (quiz instanceof OxQuiz) {
            OxQuiz oq = (OxQuiz) quiz;
            oq.setTrue(form.getAnswerOx() != null ? form.getAnswerOx() : false);
        }
        quizRepository.save(quiz); 
    }
    
    public boolean checkAnswer(Quiz quiz, String submittedAnswer) {
        if (quiz instanceof MultipleChoiceQuiz) {
            MultipleChoiceQuiz mq = (MultipleChoiceQuiz) quiz;
            try {
                int selectedIdx = Integer.parseInt(submittedAnswer);
                return mq.getCorrectOptionIndex() == selectedIdx;
            } catch (NumberFormatException e) {
                return false;
            }
        } else if (quiz instanceof ShortAnswerQuiz) {
            ShortAnswerQuiz sq = (ShortAnswerQuiz) quiz;
            String submittedTrimmed = submittedAnswer.trim().toLowerCase();
            return sq.getCorrectAnswers().stream()
                    .anyMatch(ans -> ans.trim().toLowerCase().equals(submittedTrimmed));
        } else if (quiz instanceof OxQuiz) {
            OxQuiz oq = (OxQuiz) quiz;
            boolean submittedBool = Boolean.parseBoolean(submittedAnswer);
            return oq.isTrue() == submittedBool;
        }
        return false;
    }

    public QuizAttempt saveAttempt(Quiz quiz, boolean isCorrect, String submittedAnswer) {
        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setCorrect(isCorrect);
        attempt.setSubmittedAnswer(submittedAnswer);
        return quizAttemptRepository.save(attempt);
    }
    
    public QuizAttempt getAttempt(Long attemptId) {
        return quizAttemptRepository.findById(attemptId).orElse(null);
    }
    
    public long getTotalAttempts(Quiz quiz) {
        return quizAttemptRepository.countByQuiz(quiz);
    }

    public long getCorrectAttempts(Quiz quiz) {
        return quizAttemptRepository.countByQuizAndIsCorrect(quiz, true);
    }

    public Page<Quiz> getList(int page, String kw) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = PageRequest.of(page, 10, Sort.by(sorts));

        if (kw == null || kw.trim().isEmpty()) {
            return quizRepository.findAllByHiddenFalse(pageable);
        }
        return quizRepository.findAllByKeyword(kw, pageable);
    }

    public Page<Quiz> getListByAuthor(SiteUser author, int page, String kw) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = PageRequest.of(page, 10, Sort.by(sorts));

        if (kw == null || kw.trim().isEmpty()) {
            return quizRepository.findByCreateBy(author, pageable);
        }
        return quizRepository.findAllByCreateByAndKeyword(author, kw, pageable);
    }

    // [관리자용] 전체 퀴즈 페이징 조회 (숨김 여부 상관없이)
    public Page<Quiz> getAdminList(int page, String kw) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = PageRequest.of(page, 10, Sort.by(sorts));

        if (kw == null || kw.trim().isEmpty()) {
            return quizRepository.findAll(pageable);
        }
        return quizRepository.findAllByKeywordForAdmin(kw, pageable);
    }

    public List<Quiz> getAllByAuthor(SiteUser author) {
        return quizRepository.findAllByCreateByOrderByIdDesc(author);
    }

    public void deleteMulti(List<Long> quizIds, String userid) {
        for (Long id : quizIds) {
            Quiz quiz = quizRepository.findById(id).orElse(null);
            if (quiz != null && quiz.getCreateBy().getUserid().equals(userid)) {
                quizRepository.delete(quiz);
            }
        }
    }

    // [관리자용] 유저 제재 시 모든 퀴즈 숨김
    public void hideAllByUser(SiteUser user) {
        List<Quiz> quizzes = quizRepository.findAllByCreateByOrderByIdDesc(user);
        for (Quiz q : quizzes) {
            q.setHidden(true); 
        }
        quizRepository.saveAll(quizzes);
    }

    // [관리자용] 단일 퀴즈 숨김 토글
    public void toggleHidden(Long id) {
        Quiz quiz = getQuiz(id);
        quiz.setHidden(!quiz.isHidden());
        quizRepository.save(quiz);
    }

    // [관리자용] 단일 퀴즈 삭제
    public void deleteQuiz(Long id) {
        Quiz quiz = getQuiz(id);
        quizRepository.delete(quiz);
    }
}