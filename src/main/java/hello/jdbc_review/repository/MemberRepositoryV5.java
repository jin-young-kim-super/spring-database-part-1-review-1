package hello.jdbc_review.repository;

import hello.jdbc_review.domain.Member;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.jdbc.support.SQLErrorCodeSQLExceptionTranslator;
import org.springframework.jdbc.support.SQLExceptionTranslator;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.NoSuchElementException;

/**
 * JDBC Template을 이용하여 JDBC의 코드 반복 문제 해결
 * -> 내부적으로 템플릿 콜백 패턴 이용
 * ※DB2편에서 JDBC Template에 대해 자세히 다룰 예정이고, 지금은 JDBC Template을 이용하면
 * 코드 반복 문제를 해결할 수 있다는 점만 알고 있자.
 */


@Repository
@Slf4j
public class MemberRepositoryV5 implements MemberRepository{

    // JDBC Template은 자바 표준이 아닌 스프링이 제공하는 기능이다.
    private final JdbcTemplate template;

    public MemberRepositoryV5(DataSource dataSource) {
       this.template = new JdbcTemplate(dataSource);
    }

    @Override
    public Member save(Member member)  {

        String sql = "insert into member(member_id,money) values (?,?)";

        int affeted_rows = template.update(sql, member.getMemberId(), member.getMoney());

        return member;

    }

    @Override
    public Member findById(String memberId)  {

        String sql = "select * from member where member_id = ?";

        Member member = template.queryForObject(sql, memberRowMapper(), memberId);

        return member;

    }

    // ResultSet에 있는 결과를 객체에 매핑!
    private RowMapper<Member> memberRowMapper() {
        return (rs,rowNum) -> {
            Member member = new Member();
            member.setMemberId(rs.getString("member_id"));
            member.setMoney(rs.getInt("money"));
            return member;
        };
    }

    @Override
    public void update(String memberId, int money) {

        String sql = "update member set money=? where member_id=?";

        template.update(sql,money,memberId);

    }

    @Override
    public void delete(String memberId)  {

        String sql = "delete from member where member_id=?";

        template.update(sql,memberId);
    }
}
