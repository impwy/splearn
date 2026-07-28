package yong.splearn.application.course.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.course.required.CourseRepository;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.course.CourseFixture;
import yong.splearn.support.exception.ValidationException;
import yong.splearn.support.stereotype.ApplicationServiceTest;
import yong.splearn.support.test.BaseApplicationServiceTest;

@ApplicationServiceTest
@RequiredArgsConstructor
class CourseValidatorTest extends BaseApplicationServiceTest {
    final CourseValidator courseValidator;
    final CourseRepository courseRepository;

    @Test
    void titleDuplication() {
        var instructor1 = prepareInstructor();
        var instructor2 = prepareInstructor();

        Course course1 = courseRepository.save(CourseFixture.createCourse(instructor1, "Clean Spring"));
        Course course2 = courseRepository.save(CourseFixture.createCourse(instructor2, "Clean Code"));

        courseValidator.validateForCreate(instructor1,
                                          new CourseCreateRequest(instructor1.getId(), "Spring 7", null));

        assertThatThrownBy(() -> courseValidator.validateForCreate(instructor1,
                                                                   new CourseCreateRequest(instructor1.getId(),
                                                                                           "Clean Spring",
                                                                                           null)))
                .isInstanceOfSatisfying(ValidationException.class, e -> {
                    assertThat(e.getErrors()).hasSize(1);
                });

        courseValidator.validateForCreate(instructor2,
                                          new CourseCreateRequest(instructor2.getId(), "Clean Spring", null));
    }

}