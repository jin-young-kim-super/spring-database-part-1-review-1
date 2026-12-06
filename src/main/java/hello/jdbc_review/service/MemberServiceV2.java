package hello.jdbc_review.service;


import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.MemberRepositoryV1;
import hello.jdbc_review.repository.MemberRepositoryV2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.support.JdbcUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 트랜잭션의 시작은 서비스 계층에서 시작!
 * -> 트랜잭션의 원자성 떄문에!!!
 */

@Slf4j
@RequiredArgsConstructor
public class MemberServiceV2 {

    private final MemberRepositoryV2 memberRepository;
    private final DataSource dataSource;


    public void accountTransfer(String fromId, String toId, int money) throws SQLException {
        Connection connection = dataSource.getConnection();

        try {
            // 트랜잭션 시작
            connection.setAutoCommit(false);

            // 비지니스 로직
            bizLogic(connection, fromId, toId, money);

            connection.commit(); // 트랜잭션 끝
        }catch (Exception e) {
            connection.rollback(); // 트랜잭션 끝(rollback)
            throw new IllegalStateException(e);
        }finally {
            release(connection);
        }
    }

    private void bizLogic(Connection connection,String fromId, String toId, int money) throws SQLException {
        // 비지니스 로직 시작
        Member fromMember = memberRepository.findById(connection,fromId);
        Member toMember = memberRepository.findById(connection,toId);

        memberRepository.update(connection,fromId, fromMember.getMoney() - money);
        validation(toMember); // 예외 상황 고의로 발생(rollback 상황을 위해)
        memberRepository.update(connection,toId, toMember.getMoney() + money);
    }

    // 커넥션 닫기 등
    private static void release(Connection connection) {
        if(connection != null) {
            try {
                connection.setAutoCommit(true);
                connection.close();
            }catch (Exception e) {
                log.info("error",e);
            }
        }
    }

    private static void validation(Member toMember) {
        if(toMember.getMemberId().equals("ex")) {
            throw new IllegalStateException("계좌 이체 중 예외");
        }
    }
}
