package hello.jdbc_review.repository;

import hello.jdbc_review.domain.Member;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.NoSuchElementException;

/**
 * 트랜잭션 본격 적용
 * -> 같은 트랜잭션 내에서는 항상 같은 커넥션을 사용하도록 한다.
 */


@Repository
@Slf4j
public class MemberRepositoryV2 {

    private final DataSource dataSource;

    public MemberRepositoryV2(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Member save(Member member) throws SQLException {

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
            e.printStackTrace();
            throw e;
        } finally {
            close(pstmt,null);
        }
    }


    /**
     * 트랜잭션 커넥션 동기화
     */
    public Member findById(Connection connection, String memberId) throws SQLException {

        String sql = "select * from member where member_id = ?";
        PreparedStatement pstmt = null;
        ResultSet resultSet = null;

        try {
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
            throw e;
        } finally {
            close(pstmt,resultSet);
        }
    }

    public Member findById(String memberId) throws SQLException {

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
            throw e;
        } finally {
            close(connection,pstmt,resultSet);
        }
    }

    /**
     * 트랜잭션 커넥션 동기화
     */
    public void update(Connection connection,String memberId, int money) throws SQLException {

        String sql = "update member set money=? where member_id=?";

        PreparedStatement pstmt = null;
        ResultSet resultSet = null;

        try {
            pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1,money);
            pstmt.setString(2,memberId);
            int affected_rows = pstmt.executeUpdate();
            log.info("affetec_rows={}",affected_rows);
        } catch (SQLException e) {
            log.error("db error",e);
            throw e;
        }finally {
            close(pstmt,resultSet);
        }
    }

    public void update(String memberId, int money) throws SQLException {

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
            throw e;
        }finally {
            close(connection,pstmt,resultSet);
        }
    }

    public void delete(String memberId) throws SQLException {

        Connection connection = null;
        PreparedStatement pstmt = null;
        ResultSet resultSet = null;

        try {
            String sql = "delete from member where member_id=?";
            connection = getConnection();
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1,memberId);
            pstmt.executeUpdate();

        }catch (SQLException e) {
            log.error("db error",e);
            throw e;
        }finally {
            close(pstmt,resultSet);
        }
    }

    private  Connection getConnection() throws SQLException {
        Connection connection = dataSource.getConnection();
        log.info("get connection={}, class={}",connection,connection.getClass());
        return connection;
    }


    private void close(Statement stmt, ResultSet rs) throws SQLException {
        JdbcUtils.closeResultSet(rs);
        JdbcUtils.closeStatement(stmt);
        // 커넥션 닫는 것은 서비스 계층에서 해야 한다.
        //JdbcUtils.closeConnection(connection);
    }

    private void close(Connection connection, Statement stmt, ResultSet rs) throws SQLException {
        JdbcUtils.closeResultSet(rs);
        JdbcUtils.closeStatement(stmt);
        JdbcUtils.closeConnection(connection);
    }
}
