package hello.jdbc_review.service;

import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.MemberRepository;
import hello.jdbc_review.repository.MemberRepositoryV3;
import hello.jdbc_review.repository.MemberRepositoryV4_1;
import hello.jdbc_review.repository.MemberRepositoryV4_2;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.sql.SQLException;

import static hello.jdbc_review.connection.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;



@Slf4j
@SpringBootTest // @Transaction 사용하려면 관련된 스프링 빈들이 필요!
class MemberServiceV4Test {

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    MemberServiceV4 memberService; // MemberServiceV3_3을 상속받은 Proxy 객체가 주입됨

    private static final String MEMBBER_A = "memberA";
    private static final String MEMBBER_B = "memberB";
    private static final String MEMBBER_EX = "ex";

    @TestConfiguration
    static class TestConfig {

        // 스프링 부트가 자동으로 등록하는 DataSource 구현체(HikariCP)를 주입
        // -> 스프링 컨테이너에 자동 등록된 HikariCP를 찾아서 주입
        private final DataSource dataSource;

        @Autowired
        public TestConfig(DataSource dataSource) {
            this.dataSource = dataSource;
        }

        @Bean
        MemberRepository memberRepositoryV4_2() {
            return new MemberRepositoryV4_2(dataSource);
        }

        @Bean
        MemberServiceV4 memberServiceV4() {
            return  new MemberServiceV4(memberRepositoryV4_2());
        }
    }

    @AfterEach
    void after()  {
        memberRepository.delete(MEMBBER_A);
        memberRepository.delete(MEMBBER_B);
        memberRepository.delete(MEMBBER_EX);
    }


    @Test
    @DisplayName("정상 계좌 이체")
    void accountTransfer()  {
        // given
        Member memberA = new Member(MEMBBER_A, 1000);
        Member memberB = new Member(MEMBBER_B, 1000);
        memberRepository.save(memberA);
        memberRepository.save(memberB);

        // when
        log.info("트랜잭션 시작");
        memberService.accountTransfer(memberA.getMemberId(), memberB.getMemberId(), 200);
        log.info("트랜잭션 끝");

        // then
        Member findMemberA = memberRepository.findById(MEMBBER_A);
        Member findMemberB = memberRepository.findById(MEMBBER_B);
        assertThat(findMemberA.getMoney()).isEqualTo(800);
        assertThat(findMemberB.getMoney()).isEqualTo(1200);
    }


    @Test
    @DisplayName("정상 이체 중 예외 발생 - 트랜잭션 적용 안되서 데이터 정합성 깨짐")
    void accountTransferEx()  {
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
        assertThat(findMemberA.getMoney()).isEqualTo(1000);
        assertThat(findMemberEx.getMoney()).isEqualTo(1000);
    }

}