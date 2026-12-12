package hello.jdbc_review.repository.exception;

import hello.jdbc_review.connection.ConnectionConst;
import hello.jdbc_review.domain.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.support.JdbcUtils;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;

import static hello.jdbc_review.connection.ConnectionConst.*;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class ExTranslatorV1Test {

    Repository repository;
    Service service;

    @BeforeEach
    void init() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
        repository = new Repository(dataSource);
        service = new Service(repository);
    }

    @Test
    void duplicateKeySave() {
        service.create("myId");
        // 여기서 키 중복 오류 발생!
        // -> 오류 발생 시 새로운 meberId 생성해서 다시 저장 시도!
        service.create("myId");
    }


    @Slf4j
    @RequiredArgsConstructor
    static class Service {
        private final Repository repository;

        public void create(String memberId) {
            Member member = new Member(memberId, 0);

            try {
                repository.save(member);
                log.info("회원 저장 성공, memberId={}",memberId);
            }catch (MyDuplicateKeyException e) {
                // 서비스 계층에서 비지니스 로직 재시도
                log.info("키 중복 오류!!! 복구 시도!!");
                String newMemberId = generateNewId(memberId);
                log.info("retry Id={}",newMemberId);
                repository.save(new Member(newMemberId,0));
            }
        }

        // 키 중복 오류 발생 시, 새로운 memberID 생성
        private String generateNewId(String memberId) {
            return memberId + new Random().nextInt(1000);
        }
    }

    @RequiredArgsConstructor
    static class Repository {

        private final DataSource dataSource;

        public Member save(Member member) {
            String sql = "insert into member(member_id,money) values(?,?)";

            Connection connection = null;
            PreparedStatement pstmt = null;

            try{
                connection = dataSource.getConnection();
                pstmt = connection.prepareStatement(sql);
                pstmt.setString(1,member.getMemberId());
                pstmt.setInt(2,member.getMoney());
                pstmt.executeUpdate();
                return member;
            }catch (SQLException e) {
                // h2 db 키 중복 오류 발생
                if(e.getErrorCode() == 23505) {
                    throw new MyDuplicateKeyException(e);
                }
                throw new MyDbException(e);
            }finally {
                JdbcUtils.closeStatement(pstmt);
                JdbcUtils.closeConnection(connection);
            }
        }
    }
}