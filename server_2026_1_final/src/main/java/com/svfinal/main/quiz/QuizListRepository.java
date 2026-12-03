package com.svfinal.main.quiz;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.svfinal.main.user.SiteUser;
import java.util.List;

public interface QuizListRepository extends JpaRepository<QuizList, Long> {

    // [메인페이지용] 전체 퀴즈 세트 조회 (숨김 안 된 것)
    List<QuizList> findByHiddenFalseOrderByIdDesc();

    // [메인페이지용] 키워드 검색 (숨김 안 된 것)
    @Query("SELECT ql FROM QuizList ql WHERE ql.hidden = false AND (ql.title LIKE %:kw% OR ql.keyword LIKE %:kw%) ORDER BY ql.id DESC")
    List<QuizList> findAllPublicByKeyword(@Param("kw") String kw);

    // [마이페이지용] 작성자 기반 페이징 조회
    Page<QuizList> findByCreateBy(SiteUser createBy, Pageable pageable);

    // [마이페이지용] 작성자 + 검색어 페이징 조회
    @Query("SELECT ql FROM QuizList ql WHERE ql.createBy = :createBy AND (ql.title LIKE %:kw% OR ql.keyword LIKE %:kw%)")
    Page<QuizList> findAllByCreateByAndKeyword(@Param("createBy") SiteUser createBy, @Param("kw") String kw, Pageable pageable);

    // [관리자용] 퀴즈 세트 검색어 기반 페이징 조회 (숨김 여부 무관)
    @Query("SELECT ql FROM QuizList ql WHERE ql.title LIKE %:kw% OR ql.keyword LIKE %:kw%")
    Page<QuizList> findAllByKeywordForAdmin(@Param("kw") String kw, Pageable pageable);
}