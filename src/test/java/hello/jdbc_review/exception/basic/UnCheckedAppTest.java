package hello.jdbc_review.exception.basic;

import org.junit.jupiter.api.Test;
import java.sql.SQLException;

/**
 * 이제 throws SQLException 같은 특정 기술 의존 예외 같은 것을 적어 주지 않아도 됐따.
 * => 유지/보수성 굿!
 */


public class UnCheckedAppTest {

    @Test
    void checked()  {
        Controller controller = new Controller();
        controller.request();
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
                throw new RuntimeSQLException(e);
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
