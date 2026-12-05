package hello.jdbc_review.connection;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static hello.jdbc_review.connection.ConnectionConst.*;

@Slf4j
public class ConnectionTest {

    @Test
    void driveManager() throws SQLException {

        //【자바 표준】DriverManager(항상 신규로 커넥션 획득)
        Connection connection1 = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        Connection connection2 = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        log.info("connection={}, class={}",connection1,connection1.getClass());
        log.info("connection={}, class={}",connection2,connection2.getClass());

    }

    @Test
    void driverManagerDataSource() throws SQLException {

        //【스프링】의 DriverManagerDataSource(DataSource 인터페이스 구현체)
        // -> 이것도 항상 신규로 커넥션 획득
        DriverManagerDataSource dataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
        userDataSource(dataSource);
    }

    // DataSource 인터페이스를 이용한 커넥셕 획득
    // -> 커넥션 기술이 추상화 됐기 때문에 아래와 같이 DataSource 인터페이스 하나로 HicakriCP,DBCP2,DriverManagerDataSource 등의
    // 그 어떤 커넥션 획득 구현체여도 코드 변경 없이 커넥션 획득 기술을 변경 가능
    private void userDataSource(DataSource dataSource) throws SQLException {
        Connection connection1 = dataSource.getConnection();
        Connection connection2 = dataSource.getConnection();
        log.info("connection={}, class={}",connection1,connection1.getClass());
        log.info("connection={}, class={}",connection2,connection2.getClass());
    }
}
