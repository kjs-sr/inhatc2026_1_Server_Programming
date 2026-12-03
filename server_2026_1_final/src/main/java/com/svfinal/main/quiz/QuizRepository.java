package com.svfinal.main.quiz;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.svfinal.main.user.SiteUser;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    
    // [마이페이지용] 작성자 기반 페이징 조회
    Page<Quiz> findByCreateBy(SiteUser createBy, Pageable pageable);
    
    // [마이페이지용] 작성자 기반 + 키워드/문제 내용 검색 페이징 조회
    @Query("SELECT q FROM Quiz q WHERE q.createBy = :createBy AND (q.content LIKE %:kw% OR q.keyword LIKE %:kw%)")
    Page<Quiz> findAllByCreateByAndKeyword(@Param("createBy") SiteUser createBy, @Param("kw") String kw, Pageable pageable);

    // [메인페이지용] 전체 퀴즈 페이징 조회 (숨김 처리 안 된 것만)
    Page<Quiz> findAllByHiddenFalse(Pageable pageable);

    // [메인페이지용] 검색어 기반 조회 (숨김 처리 안 된 것만)
    @Query("SELECT q FROM Quiz q WHERE q.hidden = false AND (q.content LIKE %:kw% OR q.keyword LIKE %:kw%)")
    Page<Quiz> findAllByKeyword(@Param("kw") String kw, Pageable pageable);

    // [관리자용] 모든 퀴즈 검색어 기반 조회 (숨김 여부 무관)
    @Query("SELECT q FROM Quiz q WHERE q.content LIKE %:kw% OR q.keyword LIKE %:kw%")
    Page<Quiz> findAllByKeywordForAdmin(@Param("kw") String kw, Pageable pageable);

    // 퀴즈 세트 생성 화면에서 작성자의 전체 단일 퀴즈를 불러오는 용도
    List<Quiz> findAllByCreateByOrderByIdDesc(SiteUser createBy);
}