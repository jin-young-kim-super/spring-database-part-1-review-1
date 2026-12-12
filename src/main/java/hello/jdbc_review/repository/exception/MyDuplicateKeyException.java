package hello.jdbc_review.repository.exception;

/**
 * RuntimeException이 아닌 MyDbException을 상속 받은 이유 2가지
 * ・일단 MyDbException 자체가 RuntimeException을 상속하고 있는 상태
 * ・MyDBException을 상속 받음으로서 이 예외는 DBException이라는 카테고리를 만들 수가 있다.
 *  -> 즉, 예외 계층을 만드는 것이다.
 */

public class MyDuplicateKeyException extends MyDbException{
    public MyDuplicateKeyException() {
    }

    public MyDuplicateKeyException(String message) {
        super(message);
    }

    public MyDuplicateKeyException(String message, Throwable cause) {
        super(message, cause);
    }

    public MyDuplicateKeyException(Throwable cause) {
        super(cause);
    }
}
