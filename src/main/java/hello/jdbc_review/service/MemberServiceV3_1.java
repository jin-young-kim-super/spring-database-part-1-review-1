package hello.jdbc_review.service;


import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.MemberRepositoryV2;
import hello.jdbc_review.repository.MemberRepositoryV3;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 트랜잭션 매니저 사용( 서비스 계층에서는 [트랜잭션 메니저]에 의존하고, 레포지토리 계층에서는 [트랜잭션 동기화 매니저]에 의존)
 *
 */

@Slf4j
@RequiredArgsConstructor
public class MemberServiceV3_1 {

    private final MemberRepositoryV3 memberRepository;
    //private final DataSource dataSource;
    private final PlatformTransactionManager transactionManager;


    public void accountTransfer(String fromId, String toId, int money) throws SQLException {

        // 트랜잭션 시작
        // transactionStatus : 트랜잭션 상태 정보(추후에 자세히 학습)
        TransactionStatus transactionStatus = transactionManager.getTransaction(new DefaultTransactionDefinition());

        try {
            // 비지니스 로직
            bizLogic(fromId, toId, money);
            transactionManager.commit(transactionStatus);// 트랜잭션 끝
        }catch (Exception e) {
            transactionManager.rollback(transactionStatus); // 트랜잭션 끝(rollback)
            throw new IllegalStateException(e);
        }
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
