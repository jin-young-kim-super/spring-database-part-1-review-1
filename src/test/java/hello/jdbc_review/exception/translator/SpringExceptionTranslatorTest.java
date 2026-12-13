package hello.jdbc_review.exception.translator;

import hello.jdbc_review.connection.ConnectionConst;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.support.SQLErrorCodeSQLExceptionTranslator;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static hello.jdbc_review.connection.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * 스프링이 예외를 추상화해주는 건 매우 기쁜 일이다.
 * 그러나 그 예외를 개발자가 일일이 레포지토리 계층에서 던지고 하는 작업은 매우 번거롭고, 코드가 방대해진다.
 * 그래서 스프링은 【스프링 예외 변환기】............ㅁㄴ이;ㅏㄹ;ㅁ내아리;날
 */

@Slf4j
public class SpringExceptionTranslatorTest {

    DataSource dataSource;

    @BeforeEach
    void init() {
        dataSource = new DriverManagerDataSource(URL,USERNAME,PASSWORD);
    }

    // SQL 문법 오류
    @Test
    void sqlExceptionErrorCode() {

        String sql = "select bad grammer";

        try {
            Connection connection = dataSource.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.executeUpdate();
        }catch (SQLException e) {
            // h2 DB의 SQL문법 오류 코드
            assertThat(e.getErrorCode()).isEqualTo(42122);
            int errorCode = e.getErrorCode();
            log.info("errorCode={}",errorCode);
            log.info("error",e);
        }
    }

    /**
     * 스프링 예외 변환기 적용
     */
    @Test
    void exceptionalTranslator() {
        String sql = "select bad grammer";

        try {
            Connection connection = dataSource.getConnection();
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.executeUpdate();
        }catch (SQLException e) {
            assertThat(e.getErrorCode()).isEqualTo(42122);

            // 스프링 예외 변환기 적용
            SQLErrorCodeSQLExceptionTranslator springExTranslator = new SQLErrorCodeSQLExceptionTranslator();
            DataAccessException dataAccessException = springExTranslator.translate("select", sql, e);
            log.info("dataAccessException={}",dataAccessException);
            assertThat(dataAccessException.getClass())
                    // 스프링 예외인 BadSqlGrammerException!!!!(NonTrasientDataAccessException)
                    .isEqualTo(BadSqlGrammarException.class);
        }
    }
}
