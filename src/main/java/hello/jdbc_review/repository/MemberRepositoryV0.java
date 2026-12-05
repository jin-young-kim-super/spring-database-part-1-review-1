package hello.jdbc_review.repository;

import hello.jdbc_review.connection.DBConnectionUtil;
import hello.jdbc_review.domain.Member;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.NoSuchElementException;


@Repository
@Slf4j
public class MemberRepositoryV0 {

    public Member save(Member member) throws SQLException {

        String sql = "insert into member(member_id,money) values (?,?)";

        Connection connection = null;
        PreparedStatement pstmt = null;
        try {
            connection = getConnection();
            pstmt = connection.prepareStatement(sql);
            pstmt.setString(1,member.getMemberId());
            pstmt.setInt(2,member.getMoney());
            int affected_rows = pstmt.executeUpdate();
            return member;
        }catch (SQLException e) {
            e.printStackTrace();
            throw e;
        } finally {
            close(connection,pstmt,null);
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
            close(connection,pstmt,resultSet);
        }
    }



    private  Connection getConnection() throws SQLException {
        return DBConnectionUtil.getConnection();
    }

    /**
     * close() 메서드를 만든 이유
     * 만약 pstmt.close()에 실패해서 Exception 발생 시에 그 밑의 connection.close()는 실행이 안 되 버린다.
     * 그래서 예외가 발생하더라도 connection.close()를 반드시 실행하기 위해 try-catch를 이용해서 따로 메서드를 뺴줬다.
     */
    private void close(Connection connection, Statement stmt, ResultSet rs) throws SQLException {
        if(rs != null) {
            try{
                rs.close();
            }catch (SQLException e) {
                log.info("error",e);
            }
        }

        if(stmt != null) {
             try{
                 stmt.close();
             }catch (SQLException e) {
                 log.info("error",e);
             }
        }

        if(connection != null) {
            try{
                connection.close();
            }catch (SQLException e) {
                log.info("error",e);
            }
        }
    }

}
