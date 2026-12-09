package hello.jdbc_review.repository;

import hello.jdbc_review.domain.Member;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.NoSuchElementException;

/**
 * 트랜잭션 매니저 적용
 * -> 커넥션 획득 코드 및 닫는 코드 등을 추상화!!!
 * 고로, 순수 JDBC에서 JPA로 기술 변경이 돼도 서비스 계층의 트랜잭션 코드에는 변경이 없게 한다.
 *
 * DataSourceUtils : 트랜잭션 동기화 매니저 사용 시 반드시 사용
 * (이로써, 커넥션 동기화를 위해 Connection을 파라미터로 안 넘겨 줘도 된다. 이로서 트랜잭션 코드 문제점이였던 파라미터 동기화 문제 해결)
 * -> DataSourceUtils.getConnection :
 * ・해당 커넥션이 트랜잭션 동기화 매니저가 관리하는 커넥션인 경우(트랜잭션을 사용하는 경우), 해당 커넥션 반환!
 *   -> 트랜잭션 매니저로 트랜잭션을 시작한 경우이므로, ThreadLocal에 이미 커넥션이 있다. 이 커넥션은 서비스 계층에서 시작된 트랜잭션으로 인해서
 *   트랜잭션 매니저가 생성해서 넣어 놓은 것이다.
 *
 * ・해당 커넥션이 트랜잭션 동기화 매니저가 관리하는 커넥션인 경우(트랜잭션을 사용하지 않는 경우), 신귫 생성해서 반환!
 *   -> 이로 인해서, 이전까지는 트랜잭션을 사용하는 update메서드, 사용하지 않는 update 메서드로 나눠서
 *   커넥션 동기화를 위해 Connection을 넘겨주는 update 메서드 따로, 안 넘겨주는 update 메서드 따로 만들어 줘야 했는데
 *   이제는 DataSourceUtils(정확히는 트랜잭션 동기화 매니저)가 위 경우를 알아서 판단해서 자동으로 커넥션을 생성 전략을 선택한다.
 *
 * -> DataSourceUTils.releaseConncetion : 트랜잭션 종료 시, 트랜잭션 동기화 매니저의 커넥션을 반환
 * ・해당 커넥션이 트랜잭션 동기화 매니저가 관리하는 커넥션인 경우(트랜잭션을 사용하는 경우), 해당을 커넥션을 ThreadLocal에 반환!
 *   -> 절대 커넥션을 닫는 것이 아니다! 왜냐하면 트랜잭션의 종료될 떄에만 커넥션이 닫혀야 하기 떄문!
 * ・해당 커넥션이 트랜잭션 동기화 매니저가 관리하는 커넥션이 아닌 경우(트랜잭션을 사용하지 않는 경우)
 *   -> 트랜잭션을 사용하지 않기 때문에 커넥션을 동기화할 필요도 없고 유지해야 할 필요도 없기 때문에 DataSourceUTils는
 *   아예 닫아 버린다.
 * ※getConnection(), close(Connection con...) 메서드 참조
 */


@Repository
@Slf4j
public class MemberRepositoryV3 {

    private final DataSource dataSource;

    public MemberRepositoryV3(DataSource dataSource) {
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
            close(pstmt,resultSet);
        }
    }

    private  Connection getConnection() throws SQLException {
        // 주의 : 트랜잭션 커넥션을 동기화를 위해서는 DataSourceUtils를 사용해야 한다.
        // DataSourceUilts.getConnection : 코드 내부에 【트랜잭션 동기화 매니저】가 dataSource를 가지고
        // ThreadLocal에 보관된 트랜잭션 커넥션을 꺼내는 것이다.
        Connection connection = DataSourceUtils.getConnection(dataSource);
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

        // save메서드나 update 메서드 종료 시때마다 이 메서드(close메서드)가 실행이 되는데
        // 이떄 DataSourceUtils.releaseConnection은 커넥션을 닫는 것이 아니라 트랜잭션 동기화 매니저의 ThreadLocal에
        // 어디까지나 커넥션을 보관하는 것이다.(왜냐하면 트랜잭션 종료시 떄까지 그 커넥션을 유지해야 하기 때문!)
        // JdbcUtils.closeConnection(connection);
        DataSourceUtils.releaseConnection(connection,dataSource);
    }
}
