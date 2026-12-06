package hello.jdbc_review.service;

import hello.jdbc_review.connection.ConnectionConst;
import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.MemberRepositoryV1;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.sql.SQLException;

import static hello.jdbc_review.connection.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 *  트랜잰셕 적용하지 않아 문제 발생
 */

class MemberServiceV1Test {

    private static final String MEMBBER_A = "memberA";
    private static final String MEMBBER_B = "memberB";
    private static final String MEMBBER_EX = "ex";

    MemberRepositoryV1 memberRepository;
    MemberServiceV1 memberService;

    @BeforeEach
    void before() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
        memberRepository = new MemberRepositoryV1(dataSource);

        memberService = new MemberServiceV1(memberRepository);
    }


    @AfterEach
    void after() throws SQLException {
        memberRepository.delete(MEMBBER_A);
        memberRepository.delete(MEMBBER_B);
        memberRepository.delete(MEMBBER_EX);
    }

    @Test
    @DisplayName("정상 이체")
    void accountTransfer() throws SQLException {
        // given
        Member memberA = new Member(MEMBBER_A, 1000);
        Member memberB = new Member(MEMBBER_B, 1000);
        memberRepository.save(memberA);
        memberRepository.save(memberB);

        // when
        memberService.accountTransfer(memberA.getMemberId(), memberB.getMemberId(), 200);

        // then
        Member findMemberA = memberRepository.findById(MEMBBER_A);
        Member findMemberB = memberRepository.findById(MEMBBER_B);
        assertThat(findMemberA.getMoney()).isEqualTo(800);
        assertThat(findMemberB.getMoney()).isEqualTo(1200);
    }

    @Test
    @DisplayName("정상 이체 중 예외 발생 - 트랜잭션 적용 안되서 데이터 정합성 깨짐")
    void accountTransferEx() throws SQLException {
        // given
        Member memberA = new Member(MEMBBER_A, 1000);
        Member memberEx = new Member(MEMBBER_EX, 1000);
        memberRepository.save(memberA);
        memberRepository.save(memberEx);

        // when
        Assertions.assertThatThrownBy(
                () ->  memberService.accountTransfer(memberA.getMemberId(), memberEx.getMemberId(), 200)
        ).isInstanceOf(IllegalStateException.class);

        // then
        Member findMemberA = memberRepository.findById(MEMBBER_A);
        Member findMemberEx = memberRepository.findById(MEMBBER_EX);

        // 데이터 정합성 깨짐
        assertThat(findMemberA.getMoney()).isEqualTo(800);
        assertThat(findMemberEx.getMoney()).isEqualTo(1000);
    }




}