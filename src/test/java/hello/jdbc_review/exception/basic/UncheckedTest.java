package hello.jdbc_review.exception.basic;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UncheckedTest {

    /**
     * 언체크가 올라 오기 때문에 테스트 비정상 종료
     */
    @Test
    void call_uncheckV1() {
        Service service = new Service();
        service.callUnChecked();
    }

    @Test
    void call_uncheckedV2() {
        Service service = new Service();

        assertThatThrownBy(
                () -> service.callUnChecked()).isInstanceOf(MyUnCheckedExcpetion.class);
    }

    static class MyUnCheckedExcpetion extends RuntimeException {
        public MyUnCheckedExcpetion(String message) {
            super(message);
        }
    }

    static class Service {
        Repository repository = new Repository();

        /**
         *  예외가 올라오지만, 언체크 예외이기에 try-catch, throws 생략 가능
         */
        public void callUnChecked() {
            repository.call();
        }
    }

    static class Repository {
        public void call() {
            throw new MyUnCheckedExcpetion("ex");
        }
    }
}
