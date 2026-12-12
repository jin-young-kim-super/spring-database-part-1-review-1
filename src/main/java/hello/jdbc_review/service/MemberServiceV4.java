package hello.jdbc_review.service;


import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;


/**
 * throws SQLException 부분이 사라지며, 드디어 서비스 계층의 예외 누수 문제가 해결됐다.
 * -> 이제야 서비스 계층이 순수 자바 로직으로 완성됐다.
 */

@Slf4j
@RequiredArgsConstructor
public class MemberServiceV4 {

    private final MemberRepository memberRepository;

    @Transactional
    public void accountTransfer(String fromId, String toId, int money)  {
        bizLogic(fromId, toId, money);
    }

    private void bizLogic(String fromId, String toId, int money) {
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
