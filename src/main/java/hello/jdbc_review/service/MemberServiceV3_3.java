package hello.jdbc_review.service;


import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.MemberRepositoryV3;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.SQLException;

/**
 * 트랜잭션 AOP 적용
 * -> 이제 SQLExcpetion 말고는 서비스 계층에 순수 비지니스 로직만 남음
 */

@Slf4j
@RequiredArgsConstructor
//@Transactional -> 서비스 클래스 내 모든 메서드에 트랜잭션 적용한다는 의미
public class MemberServiceV3_3 {

    private final MemberRepositoryV3 memberRepository;

    @Transactional
    public void accountTransfer(String fromId, String toId, int money) throws SQLException {
        bizLogic(fromId, toId, money);
    }

    private void bizLogic(String fromId, String toId, int money) throws SQLException {
        // 비지니스 로직 시작
        Member fromMember = memberRepository.findById(fromId);
        Member toMember = memberRepository.findById(toId);

        memberRepository.update(fromId, fromMember.getMoney() - money);
        validation(toMember); // 예외 상황 고의로 발생(rollback 상황을 위해)
        memberRepository.update(toId, toMember.getMoney() + money);
    }

    private static void validation(Member toMember) {
        if(toMember.getMemberId().equals("ex")) {
            throw new IllegalStateException("계좌 이체 중 예외");
        }
    }
}
