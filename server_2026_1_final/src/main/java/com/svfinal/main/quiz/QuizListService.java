package com.svfinal.main.quiz;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.svfinal.main.user.SiteUser;
import com.svfinal.main.user.SiteUserService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class QuizListService {

    private final QuizListRepository quizListRepository;
    private final QuizRepository quizRepository;
    private final SiteUserService siteUserService;
    private final QuizListAttemptRepository quizListAttemptRepository; 

    public void create(QuizListCreateForm form, String userid) {
        SiteUser author = siteUserService.getUser(userid);
        QuizList quizList = new QuizList();
        quizList.setTitle(form.getTitle());
        quizList.setDescription(form.getDescription());
        quizList.setKeyword(form.getKeyword());
        quizList.setCreateBy(author);
        quizList.setCreateDate(LocalDateTime.now());
        
        quizList.setHidden(form.isHidden());
        quizList.setRandomOrder(form.isRandomOrder());

        if (form.getQuizIds() != null && !form.getQuizIds().isEmpty()) {
            int order = 1;
            for (Long qId : form.getQuizIds()) {
                Quiz q = quizRepository.findById(qId).orElse(null);
                if (q != null) {
                    QuizListItem item = new QuizListItem();
                    item.setQuizList(quizList);
                    item.setQuiz(q);
                    item.setListOrder(order++);
                    quizList.getItems().add(item);
                }
            }
        }
        quizListRepository.save(quizList);
    }

    public List<QuizList> getPublicLists(String kw) {
        if (kw == null || kw.trim().isEmpty()) {
            return quizListRepository.findByHiddenFalseOrderByIdDesc();
        }
        return quizListRepository.findAllPublicByKeyword(kw);
    }

    public Page<QuizList> getListByAuthor(SiteUser author, int page, String kw) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("id")); 
        Pageable pageable = PageRequest.of(page, 10, Sort.by(sorts));

        if (kw == null || kw.trim().isEmpty()) {
            return quizListRepository.findByCreateBy(author, pageable);
        }
        return quizListRepository.findAllByCreateByAndKeyword(author, kw, pageable);
    }

    // [관리자용] 전체 퀴즈 세트 페이징 조회 (숨김 여부 상관없이)
    public Page<QuizList> getAdminList(int page, String kw) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = PageRequest.of(page, 10, Sort.by(sorts));

        if (kw == null || kw.trim().isEmpty()) {
            return quizListRepository.findAll(pageable);
        }
        return quizListRepository.findAllByKeywordForAdmin(kw, pageable);
    }

    public void deleteMulti(List<Long> listIds, String userid) {
        for (Long id : listIds) {
            QuizList quizList = quizListRepository.findById(id).orElse(null);
            if (quizList != null && quizList.getCreateBy().getUserid().equals(userid)) {
                quizListRepository.delete(quizList);
            }
        }
    }

    public void modify(QuizList quizList, QuizListCreateForm form) {
        quizList.setTitle(form.getTitle());
        quizList.setDescription(form.getDescription());
        quizList.setKeyword(form.getKeyword());
        quizList.setHidden(form.isHidden());
        quizList.setRandomOrder(form.isRandomOrder());

        quizList.getItems().clear();

        if (form.getQuizIds() != null && !form.getQuizIds().isEmpty()) {
            int order = 1;
            for (Long qId : form.getQuizIds()) {
                Quiz q = quizRepository.findById(qId).orElse(null);
                if (q != null) {
                    QuizListItem item = new QuizListItem();
                    item.setQuizList(quizList);
                    item.setQuiz(q);
                    item.setListOrder(order++);
                    quizList.getItems().add(item);
                }
            }
        }
        quizListRepository.save(quizList);
    }

    public QuizList getQuizList(Long id) {
        return quizListRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 퀴즈 세트를 찾을 수 없습니다."));
    }

    public QuizListAttempt saveListAttempt(QuizList quizList, int correctCount, int totalCount) {
        QuizListAttempt attempt = new QuizListAttempt();
        attempt.setQuizList(quizList);
        attempt.setCorrectCount(correctCount);
        attempt.setTotalCount(totalCount);
        attempt.setScoreRatio(totalCount > 0 ? (double) correctCount / totalCount : 0.0);
        return quizListAttemptRepository.save(attempt);
    }

    public QuizListAttempt getListAttempt(Long attemptId) {
        return quizListAttemptRepository.findById(attemptId).orElse(null);
    }

    public double calculateTopPercent(QuizList quizList, double myScoreRatio) {
        long totalAttempts = quizListAttemptRepository.countByQuizList(quizList);
        if (totalAttempts <= 1) return 1.0; 
        long higherScores = quizListAttemptRepository.countByQuizListAndScoreRatioGreaterThan(quizList, myScoreRatio);
        double rankRatio = ((double) higherScores / totalAttempts) * 100.0;
        return Math.max(1.0, Math.round(rankRatio * 10) / 10.0);
    }

    // [관리자용] 유저 제재 시 해당 유저의 퀴즈 세트를 모두 숨김
    public void hideAllByUser(SiteUser user) {
        Pageable unpaged = Pageable.unpaged();
        Page<QuizList> lists = quizListRepository.findByCreateBy(user, unpaged);
        for (QuizList ql : lists) {
            ql.setHidden(true);
        }
        quizListRepository.saveAll(lists);
    }

    // [관리자용] 단일 퀴즈 세트 숨김 토글
    public void toggleHidden(Long id) {
        QuizList quizList = getQuizList(id);
        quizList.setHidden(!quizList.isHidden());
        quizListRepository.save(quizList);
    }

    // [관리자용] 단일 퀴즈 세트 삭제
    public void deleteQuizList(Long id) {
        QuizList quizList = getQuizList(id);
        quizListRepository.delete(quizList);
    }
}