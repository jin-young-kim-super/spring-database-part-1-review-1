package hello.jdbc_review.repository;

import com.zaxxer.hikari.HikariDataSource;
import hello.jdbc_review.connection.ConnectionConst;
import hello.jdbc_review.domain.Member;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.sql.SQLException;
import java.util.NoSuchElementException;

import static hello.jdbc_review.connection.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
class MemberRepositoryV1Test {

    MemberRepositoryV1 memberRepository;

    @BeforeEach
    void beforeEach() {
        // HikariDataSource 구현체를 사용
        // -> 별도의 쓰레드로 아래 커넥션 생성!!!
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(URL);
        dataSource.setUsername(USERNAME);
        dataSource.setPassword(PASSWORD);
        memberRepository = new MemberRepositoryV1(dataSource);
    }

    @Test
    void crud() throws SQLException, InterruptedException {
        // 회원 등록
        Member member = new Member("memberV10",10000);
        memberRepository.save(member);

        // 회원 조회
        Member findMember = memberRepository.findById(member.getMemberId());
        log.info("findMember={}",findMember);
        assertThat(findMember).isEqualTo(member);

        // 회원 수정
        memberRepository.update(member.getMemberId(),10);
        Member updateMember = memberRepository.findById(member.getMemberId());
        assertThat(updateMember.getMoney()).isEqualTo(10);

        // 회원 삭제
        memberRepository.delete(member.getMemberId());
        Assertions.assertThatThrownBy(
                () -> memberRepository.findById(member.getMemberId()))
                .isInstanceOf(NoSuchElementException.class);
        Thread.sleep(1000);
    }
}