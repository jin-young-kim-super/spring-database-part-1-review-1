package hello.jdbc_review.repository;

import hello.jdbc_review.domain.Member;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class MemberRepositoryV0Test {

    MemberRepositoryV0 memberRepository = new MemberRepositoryV0();

    @Test
    void crud() throws SQLException {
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

    }
}