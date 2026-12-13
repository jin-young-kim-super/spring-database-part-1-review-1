package hello.jdbc_review.repository;

import hello.jdbc_review.domain.Member;
import hello.jdbc_review.repository.exception.MyDbException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.jdbc.support.SQLErrorCodeSQLExceptionTranslator;
import org.springframework.jdbc.support.SQLExceptionTranslator;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.NoSuchElementException;

/**
 * SQLExceptionTranslator 추가(스프링 예외 변환기)
 */


@Repository
@Slf4j
public class MemberRepositoryV4_2 implements MemberRepository{

    private final DataSource dataSource;
    private final SQLExceptionTranslator springExceptiontranslator;

    public MemberRepositoryV4_2(DataSource dataSource) {
        this.dataSource = dataSource;
        springExceptiontranslator = new SQLErrorCodeSQLExceptionTranslator(dataSource);
    }

    @Override
    public Member save(Member member)  {

        String sql = "insert into member(member_id,money) values (?,?)";

        Connection connection = null;
        PreparedStatement pstmt = null;

        try {
            connection = dataSource.getConnection();
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1,member.getMemberId());
            pstmt.setInt(2,member.getMoney());
            int affected_rows = pstmt.executeUpdate();
            return member;
        }catch (SQLException e) {
            log.error("ex",e);
            // 스프링 예외 변환기 적용
            DataAccessException dataAccessException = springExceptiontranslator.translate("save", sql, e);
            throw dataAccessException;
        } finally {
            close(pstmt,null);
        }
    }

    @Override
    public Member findById(String memberId)  {

        String sql = "select * from member where member_id = ?";
        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet resultSet = null;

        try {
            connection = getConnection();
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1,memberId);
            resultSet = pstmt.executeQuery();
            if(resultSet.next()) {
                Member member = new Member();
                member.setMemberId(resultSet.getString("member_id"));
                member.setMoney(resultSet.getInt("money"));
                return member;
            } else {
                throw new NoSuchElementException("member not found");
            }
        }catch (SQLException e) {
            log.error("db error",e);
            // 스프링 예외 변환기 적용
            DataAccessException dataAccessException = springExceptiontranslator.translate("findById", sql, e);
            throw dataAccessException;
        } finally {
            close(connection,pstmt,resultSet);
        }
    }

    @Override
    public void update(String memberId, int money) {

        String sql = "update member set money=? where member_id=?";

        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet resultSet = null;

        try {
            connection = getConnection();
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1,money);
            pstmt.setString(2,memberId);
            int affected_rows = pstmt.executeUpdate();
            log.info("affetec_rows={}",affected_rows);
        } catch (SQLException e) {
            log.error("db error",e);
            // 스프링 예외 변환기 적용
            DataAccessException dataAccessException = springExceptiontranslator.translate("update", sql, e);
            throw dataAccessException;
        }finally {
            close(connection,pstmt,resultSet);
        }
    }

    @Override
    public void delete(String memberId)  {

        String sql = "delete from member where member_id=?";

        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet resultSet = null;

        try {

            connection = getConnection();
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1,memberId);
            pstmt.executeUpdate();

        }catch (SQLException e) {
            log.error("db error",e);
            // 스프링 예외 변환기 적용
            DataAccessException dataAccessException = springExceptiontranslator.translate("delete", sql, e);
            throw dataAccessException;
        }finally {
            close(pstmt,resultSet);
        }
    }

    private  Connection getConnection() {
        // 주의 : 트랜잭션 커넥션을 동기화를 위해서는 DataSourceUtils를 사용해야 한다.
        // DataSourceUilts.getConnection : 코드 내부에 【트랜잭션 동기화 매니저】가 dataSource를 가지고
        // ThreadLocal에 보관된 트랜잭션 커넥션을 꺼내는 것이다.
        Connection connection = DataSourceUtils.getConnection(dataSource);
        log.info("get connection={}, class={}",connection,connection.getClass());
        return connection;
    }


    private void close(Statement stmt, ResultSet rs)  {
        JdbcUtils.closeResultSet(rs);
        JdbcUtils.closeStatement(stmt);
        // 커넥션 닫는 것은 서비스 계층에서 해야 한다.
        //JdbcUtils.closeConnection(connection);
    }

    private void close(Connection connection, Statement stmt, ResultSet rs)  {
        JdbcUtils.closeResultSet(rs);
        JdbcUtils.closeStatement(stmt);

        // save메서드나 update 메서드 종료 시때마다 이 메서드(close메서드)가 실행이 되는데
        // 이떄 DataSourceUtils.releaseConnection은 커넥션을 닫는 것이 아니라 트랜잭션 동기화 매니저의 ThreadLocal에
        // 어디까지나 커넥션을 보관하는 것이다.(왜냐하면 트랜잭션 종료시 떄까지 그 커넥션을 유지해야 하기 때문!)
        // JdbcUtils.closeConnection(connection);
        DataSourceUtils.releaseConnection(connection,dataSource);
    }
}
