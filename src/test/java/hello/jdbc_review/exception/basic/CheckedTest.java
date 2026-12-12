package hello.jdbc_review.exception.basic;

import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Slf4j
public class CheckedTest {


    @Test
    void checked_catch() {
        Service service = new Service();
        // try-catch로 예외를 잡았기 때문에 예외가 더이상 올라오지 않는다.(테스트 코드 정상 실행)
        service.callCatch();
    }

    // throws로 체크 예외가 올라 온다(테스트 코드 비정상 실행)
    @Test
    void checked_throwsV1() throws MyCheckedExcpetion {
        Service service = new Service();
        service.callThrows();
    }

    @Test
    void checked_throwsV2() {
        Service service = new Service();
        assertThatThrownBy(
                ()-> service.callThrows()).isInstanceOf(MyCheckedExcpetion.class);
    }





    // Exception -> 체크 예외
    static class MyCheckedExcpetion extends Exception {
        public MyCheckedExcpetion(String message) {
            super(message);
        }
    }

    static class Service {

        private Repository repository = new Repository();

        /**
         * try-catch로 체크 예외 잡는 경우
         */
        public void callCatch() {
            try {
                repository.call();
            } catch (MyCheckedExcpetion e) {
                // 예외를 여기서 잡음
                log.info("예외 처리, message={}",e.getMessage(),e);
            }
        }

        /**
         * 체크 예외를 또 다시 던지는 경우
         */
        public void callThrows() throws MyCheckedExcpetion {
            repository.call();
        }
    }

    static class Repository {
        // MyCheckedExcpetion는 체크 예외이다.
        // 그래서 call 메서드 내부에서 try-catch로 잡거나 call 메서드 옆에 throws로 던져야 한다.
         public void call() throws MyCheckedExcpetion {
             throw new MyCheckedExcpetion("ex");
         }
    }
}
