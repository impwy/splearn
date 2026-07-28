package yong.splearn.application.course.provided;

import yong.splearn.domain.course.Course;
import yong.splearn.domain.instructor.Instructor;
import yong.splearn.support.exception.ValidationException;

public interface CourseValidator {
    void validateForCreate(Instructor instructor, CourseCreateRequest createRequest) throws ValidationException;

    void validateForUpdate(Course course, CourseInfoUpdateRequest infoUpdateRequest);
}
