package hello.jdbc_review.exception.basic;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;

/**
 * 이제 throws SQLException 같은 특정 기술 의존 예외 같은 것을 적어 주지 않아도 됐따.
 * => 유지/보수성 굿!
 */

@Slf4j
public class UnCheckedAppTest {

    @Test
    void checked()  {
        Controller controller = new Controller();
        controller.request();
    }

    @Test
    void printEx() {
        Controller controller = new Controller();
        try {
            controller.request();
        }catch (Exception e) {
            // 스텍 트레이스 출력
            // -> 이건 System.out.println을 통해서 출력되기 떄문에 실무에서는 log로 출력시켜야 함
            //e.printStackTrace();

            //log로 스텍 트레이스 출력
            log.info("ex",e);
        }
    }


    static class Controller {
        Service service = new Service();

        public void request() {
            service.logic();
        }
    }

    static class Service {

        NetworkClient networkClient = new NetworkClient();
        Repository repository = new Repository();

        public void logic()  {
            repository.call();
            networkClient.call();
        }

    }

    static class NetworkClient {
        public void call() {
            throw new RuntimeConnectionException("ex");
        }
    }

    static class Repository {
        public void call()  {
            try {
                runSQL();
            }catch (SQLException e) {
                // 언체크 예외로 변환 : 더이상 try-catch,throws를 안해도 된다.
                throw new RuntimeSQLException(e); // 기존 예외 포함(포함하지 않으면 SQLExcpetion 오류가 스택 트레이스에 출력이 안된다)
            }
        }

        public void runSQL() throws SQLException {
            throw new SQLException("ex");
        }
    }

    static class RuntimeConnectionException extends RuntimeException {
        public RuntimeConnectionException(String message) {
            super(message);
        }
    }

    static class RuntimeSQLException extends RuntimeException {
        public RuntimeSQLException(Throwable cause) {
            super(cause);
        }
    }

}
