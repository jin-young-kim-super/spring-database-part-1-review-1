package hello.jdbc_review.exception.basic;

import org.junit.jupiter.api.Test;

import java.net.ConnectException;
import java.sql.SQLException;

/**
 * 체크 에외 발생 시, 각 계층마다 try-catch,throws를 일일이 명시하는 게 얼마나 좆같은 지 보여주는 예시
 * -> 복구 불가능한 예외임에도 불구하고 일일이 throws를 해줘야 한다. 그냥 예외가 터지게 놔둬야 하는데..
 * 예외가 터지게 놔두고 개발자가 빨리 인지하도록 알림을 뜨게 하는 게 정답이다.
 */


public class CheckedAppTest {

    @Test
    void checked() throws SQLException, ConnectException {
        Controller controller = new Controller();
        controller.request();
    }


    static class Controller {
        Service service = new Service();

        public void request() throws SQLException, ConnectException {
            service.logic();
        }
    }

    static class Service {

        NetworkClient networkClient = new NetworkClient();
        Repository repository = new Repository();

        public void logic() throws ConnectException, SQLException {
            repository.call();
            networkClient.call();
        }

    }

    static class NetworkClient {
        // ConnectionException : 체크 예외
        public void call() throws ConnectException {
            throw new ConnectException("ex");
        }
    }

    static class Repository {
        // SQLException : 체크 예외
        public void call() throws SQLException {
            throw new SQLException("ex");
        }
    }
}
