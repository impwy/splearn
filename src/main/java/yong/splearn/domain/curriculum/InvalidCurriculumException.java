package yong.splearn.domain.curriculum;

public class InvalidCurriculumException extends RuntimeException {
    public InvalidCurriculumException() {
    }

    public InvalidCurriculumException(String message) {
        super(message);
    }
}
