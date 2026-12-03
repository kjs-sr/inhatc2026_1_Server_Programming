package com.svfinal.main;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.svfinal.main.comment.CommentService;
import com.svfinal.main.quiz.Quiz;
import com.svfinal.main.quiz.QuizCreateForm;
import com.svfinal.main.quiz.QuizList;
import com.svfinal.main.quiz.QuizListCreateForm;
import com.svfinal.main.quiz.QuizListService;
import com.svfinal.main.quiz.QuizService;
import com.svfinal.main.user.SiteUser;
import com.svfinal.main.user.SiteUserService;

@SpringBootTest
public class Server20261FinalApplicationTests {

    @Autowired
    private SiteUserService siteUserService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuizListService quizListService;

    @Autowired
    private CommentService commentService;

    @Test
    @DisplayName("대량의 더미 데이터 일괄 생성 테스트")
    void createDummyData() {
        
        // 1. 이미 대량의 더미 데이터가 존재하는지 확인 (중복 생성 방지)
        if (!quizListService.getPublicLists("풀스택 웹 개발자 종합 테스트").isEmpty()) {
            System.out.println("이미 대량의 더미 데이터가 존재하여 생성을 생략합니다.");
            return;
        }

        // 2. 가상 회원 조회 및 생성 (어드민은 존재하면 가져오고 없으면 생성)
        SiteUser admin = siteUserService.existsByUserid("admin") ? siteUserService.getUser("admin") : siteUserService.create("admin", "1234", "관리자");
        SiteUser user1 = siteUserService.existsByUserid("user1") ? siteUserService.getUser("user1") : siteUserService.create("user1", "1234", "자바초보");
        SiteUser user2 = siteUserService.existsByUserid("user2") ? siteUserService.getUser("user2") : siteUserService.create("user2", "1234", "퀴즈마스터");
        SiteUser user3 = siteUserService.existsByUserid("user3") ? siteUserService.getUser("user3") : siteUserService.create("user3", "1234", "스프링장인");
        SiteUser user4 = siteUserService.existsByUserid("user4") ? siteUserService.getUser("user4") : siteUserService.create("user4", "1234", "프론트엔더");
        SiteUser user5 = siteUserService.existsByUserid("user5") ? siteUserService.getUser("user5") : siteUserService.create("user5", "1234", "데이터베이스왕");

        System.out.println("회원 데이터 준비 완료");

        // 3. 다양한 주제의 단일 퀴즈 12개 생성
        // [Java]
        Quiz q1 = createMultipleChoice(admin, "자바의 접근 제어자가 아닌 것은?", Arrays.asList("public", "private", "protected", "internal"), 3, "자바,접근제어자");
        Quiz q2 = createOxQuiz(user1, "자바에서 String은 기본형(Primitive) 타입이다.", false, "자바,String,자료형");
        Quiz q3 = createShortAnswer(user2, "객체 지향 프로그래밍에서 클래스의 인스턴스를 무엇이라고 하는가?", "객체, object, 인스턴스", "객체지향,자바");
        Quiz q4 = createMultipleChoice(user3, "자바에서 예외 처리를 위해 사용하는 블록은?", Arrays.asList("if-else", "try-catch", "switch-case", "for-each"), 1, "자바,예외처리");

        // [Spring]
        Quiz q5 = createMultipleChoice(admin, "스프링 부트의 기본 내장 웹 서버(WAS)는?", Arrays.asList("Tomcat", "Undertow", "Jetty", "Netty"), 0, "스프링부트,WAS");
        Quiz q6 = createOxQuiz(user2, "스프링 프레임워크에서 의존성 주입(DI)은 개발자가 직접 객체를 생성하여 할당하는 방식이다.", false, "스프링,DI,IoC");
        Quiz q7 = createShortAnswer(user3, "스프링에서 클라이언트의 요청을 가장 먼저 받는 프론트 컨트롤러의 이름은?", "DispatcherServlet, 디스패처서블릿", "스프링,MVC");
        Quiz q8 = createMultipleChoice(user4, "Spring Data JPA에서 데이터를 저장하거나 병합할 때 사용하는 기본 메서드는?", Arrays.asList("insert()", "update()", "save()", "persist()"), 2, "스프링,JPA");

        // [DB & Web]
        Quiz q9 = createMultipleChoice(admin, "다음 중 NoSQL 데이터베이스가 아닌 것은?", Arrays.asList("MongoDB", "Redis", "MySQL", "Cassandra"), 2, "DB,NoSQL");
        Quiz q10 = createOxQuiz(user5, "RDBMS에서 기본키(Primary Key)는 null 값을 가질 수 있다.", false, "DB,PK");
        Quiz q11 = createShortAnswer(user5, "데이터베이스에서 데이터의 중복을 최소화하기 위해 테이블을 쪼개는 과정을 무엇이라고 하는가?", "정규화, normalization", "DB,정규화");
        Quiz q12 = createMultipleChoice(user4, "HTTP 상태 코드 중 'Not Found'를 의미하는 코드는?", Arrays.asList("200", "301", "404", "500"), 2, "HTTP,웹,네트워크");

        System.out.println("단일 퀴즈 데이터 생성 완료");

        // 4. 퀴즈 세트 3개 생성
        // 세트 1: 자바
        QuizListCreateForm l1Form = new QuizListCreateForm();
        l1Form.setTitle("자바 기초 마스터하기");
        l1Form.setDescription("자바 프로그래밍 언어의 기초 개념을 테스트합니다. 필수적인 내용이니 꼭 맞춰보세요!");
        l1Form.setKeyword("자바,기초");
        l1Form.setRandomOrder(false); // 순차 진행
        l1Form.setHidden(false);
        l1Form.setQuizIds(Arrays.asList(q1.getId(), q2.getId(), q3.getId(), q4.getId()));
        quizListService.create(l1Form, user2.getUserid());
        
        // 세트 2: 스프링
        QuizListCreateForm l2Form = new QuizListCreateForm();
        l2Form.setTitle("스프링 부트 핵심 모의고사");
        l2Form.setDescription("스프링 부트와 관련된 핵심 지식들을 점검해보세요. 당신의 백엔드 실력은?");
        l2Form.setKeyword("스프링,웹개발");
        l2Form.setRandomOrder(true); // 랜덤 진행
        l2Form.setHidden(false);
        l2Form.setQuizIds(Arrays.asList(q5.getId(), q6.getId(), q7.getId(), q8.getId()));
        quizListService.create(l2Form, admin.getUserid());

        // 세트 3: 풀스택
        QuizListCreateForm l3Form = new QuizListCreateForm();
        l3Form.setTitle("풀스택 웹 개발자 종합 테스트");
        l3Form.setDescription("프론트엔드, 백엔드, 데이터베이스까지 전반적인 지식을 종합적으로 테스트합니다.");
        l3Form.setKeyword("풀스택,종합");
        l3Form.setRandomOrder(true); // 랜덤 진행
        l3Form.setHidden(false);
        l3Form.setQuizIds(Arrays.asList(q3.getId(), q6.getId(), q9.getId(), q10.getId(), q11.getId(), q12.getId()));
        quizListService.create(l3Form, user3.getUserid());

        System.out.println("퀴즈 세트 데이터 생성 완료");

        // 5. 풍성한 댓글 데이터 생성
        commentService.createForQuiz(q1, "internal은 C#에서 쓰는 거였죠? 자바스크립트랑 헷갈렸네요 ㅠㅠ", user1);
        commentService.createForQuiz(q3, "문제 좋아요! 객체지향의 핵심이죠.", user4);
        commentService.createForQuiz(q5, "스프링부트는 내장 톰캣 덕분에 세팅이 너무 편리하죠~", user5);
        commentService.createForQuiz(q9, "NoSQL은 요즘 필수인 것 같아요.", user3);
        commentService.createForQuiz(q12, "404의 악몽... 개발자라면 다들 아시죠? ㅋㅋㅋ", user2);

        // 방금 만든 퀴즈 세트들을 제목으로 찾아와서 댓글 달기
        List<QuizList> publicLists = quizListService.getPublicLists("");
        QuizList list1 = publicLists.stream().filter(l -> l.getTitle().equals("자바 기초 마스터하기")).findFirst().orElse(null);
        QuizList list2 = publicLists.stream().filter(l -> l.getTitle().equals("스프링 부트 핵심 모의고사")).findFirst().orElse(null);
        QuizList list3 = publicLists.stream().filter(l -> l.getTitle().equals("풀스택 웹 개발자 종합 테스트")).findFirst().orElse(null);

        if (list1 != null) {
            commentService.createForQuizList(list1, "자바 기초 잡는데 최고입니다!", user4);
            commentService.createForQuizList(list1, "문제가 너무 쉬운 거 아닌가요? 다 맞췄어요 ㅎㅎ", user5);
        }
        if (list2 != null) {
            commentService.createForQuizList(list2, "스프링은 역시 어렵네요. 더 공부해야겠습니다.", user1);
            commentService.createForQuizList(list2, "DI 개념이 헷갈렸는데 덕분에 확실히 잡고 갑니다.", user3);
        }
        if (list3 != null) {
            commentService.createForQuizList(list3, "풀스택의 길은 멀고도 험하네요. 6문제 중에 반이나 틀림 ㅠ", user2);
            commentService.createForQuizList(list3, "다양한 문제가 섞여있어서 좋아요!!", user1);
            commentService.createForQuizList(list3, "난이도 조절이 잘 되어 있네요. 훌륭한 세트입니다.", admin);
        }

        System.out.println("대량의 더미 데이터 생성이 성공적으로 완료되었습니다.");
    }

    // --- 데이터 생성을 돕는 헬퍼 메서드 ---

    private Quiz createMultipleChoice(SiteUser author, String content, List<String> options, int answerIdx, String keyword) {
        QuizCreateForm form = new QuizCreateForm();
        form.setQuizType("MULTIPLE");
        form.setContent(content);
        form.setOptions(options);
        form.setCorrectOptionIndex(answerIdx);
        form.setKeyword(keyword);
        form.setHidden(false);
        return quizService.create(form, author.getUserid());
    }

    private Quiz createOxQuiz(SiteUser author, String content, boolean answer, String keyword) {
        QuizCreateForm form = new QuizCreateForm();
        form.setQuizType("OX");
        form.setContent(content);
        form.setAnswerOx(answer);
        form.setKeyword(keyword);
        form.setHidden(false);
        return quizService.create(form, author.getUserid());
    }

    private Quiz createShortAnswer(SiteUser author, String content, String answer, String keyword) {
        QuizCreateForm form = new QuizCreateForm();
        form.setQuizType("SHORT");
        form.setContent(content);
        form.setCorrectAnswer(answer);
        form.setKeyword(keyword);
        form.setHidden(false);
        return quizService.create(form, author.getUserid());
    }
}