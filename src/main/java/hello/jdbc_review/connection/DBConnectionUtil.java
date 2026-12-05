package hello.jdbc_review.connection;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static hello.jdbc_review.connection.ConnectionConst.*;

@Slf4j
public class DBConnectionUtil {

    public static Connection getConnection() throws SQLException {
        try {
            // DriverManager :
            // 만약 외부 라이브러리에 h2, MySql 드라이버가 있은 경우, 해당 드라이버 구현체를 통해서
            // 접속 정보를 하나하나 넣어 보고 커넥션 획득에 성공하면 DriverManager가 Connection을 반환.
            Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            log.info("get connection={}, class={}",connection,connection.getClass());
            return connection;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
