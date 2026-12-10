package hello.jdbc_review.service;


import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.MemberRepositoryV3;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.SQLException;

/**
 * 트랜잭션 템플릿 콜백 적용 :  트랜잭션 시작/커밋/롤백 로직이 제거됐다.
 *
 */

@Slf4j
public class MemberServiceV3_2 {

    private final MemberRepositoryV3 memberRepository;
    private final TransactionTemplate transactionTemplate;
    //private final PlatformTransactionManager transactionManager;

    // 생성자를 통해서 트랜잭션 매니저를 주입 받아, 트랜잭션 템플릿에 주입!(메모 참조)
    public MemberServiceV3_2(PlatformTransactionManager transactionManager, MemberRepositoryV3 memberRepository) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.memberRepository = memberRepository;
    }

    public void accountTransfer(String fromId, String toId, int money)  {
        // TransactionTemplate안에서 트랜잭션 매니저가 해주는 모든 역할을 다 해준다.
        // -> 그래서 생성자에서 TransactionTemplate 생성자 매개변수에 트랜잭션 매니저를 주입
        transactionTemplate.executeWithoutResult((transactionStatus -> {
            //비지니스 로직
            try {
                bizLogic(fromId, toId, money);
            } catch (SQLException e) {
                // 스프링의 롤백 규칙 : 언체크 예외 발생시에만 롤백한다.
                // -> 체크 예외의 경우 스프링은 커밋을 하는 정책을 가진다고 하는데, 자세한 것은 뒤에서 학습한다고 한다.
                // 이 람다 안에서는 비지니스 로직에서 체크 예외(SQLException)이 발생해도 기존과 같이 throws SQLException처럼 밖으로 던지지 못하므로
                // catch 안에서 잡아서 언체크 예외(런타임 예외, IllegalStateExcpetion)로 전환해서, 예외 발생 시 롤백하도록 했따고 하는데
                // 지금은 자세히 몰라도 된다고 함
                throw new IllegalStateException(e); // 언체크 예외(런타임 예외)
            }
        }));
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
