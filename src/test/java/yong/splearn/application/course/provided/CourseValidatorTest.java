package yong.splearn.application.course.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.course.required.CourseRepository;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.course.CourseFixture;
import yong.splearn.domain.curriculum.Curriculum;
import yong.splearn.support.exception.ValidationException;
import yong.splearn.support.stereotype.ApplicationServiceTest;
import yong.splearn.support.test.BaseApplicationServiceTest;

@ApplicationServiceTest
@RequiredArgsConstructor
class CourseValidatorTest extends BaseApplicationServiceTest {
    final CourseValidator courseValidator;
    final CourseRepository courseRepository;
    final CoursePublisher coursePublisher;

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

    @Test
    void titleDuplicationForUpdate() {
        var instructor1 = prepareInstructor();
        var instructor2 = prepareInstructor();

        Course course1_1 = courseRepository.save(CourseFixture.createCourse(instructor1, "Clean Spring"));
        Course course1_2 = courseRepository.save(CourseFixture.createCourse(instructor1, "Clean Code"));
        Course course2 = courseRepository.save(CourseFixture.createCourse(instructor2, "Clean Spring"));

        courseValidator.validateForUpdate(course1_1,
                                          CourseFixture.createCourseInfoUpdateRequest(course1_1.getTitle(),
                                                                                      null));

        assertThatThrownBy(
                () -> {
                    CourseInfoUpdateRequest courseInfoUpdateRequest =
                            CourseFixture.createCourseInfoUpdateRequest(course1_2.getTitle(), null);

                    courseValidator.validateForUpdate(course1_1, courseInfoUpdateRequest);
                }).isInstanceOfSatisfying(ValidationException.class, e -> {
            assertThat(e.getErrors()).hasSize(1);
        });
    }

    @Test
    void submitForReviewFailInvalidCurriculum() {
        Course course = prepareCourse();
        Curriculum curriculum = prepareCurriculumSectionsAndLessons(course);
        curriculum.removeLesson(2, 0);

        assertThatThrownBy(() -> coursePublisher.submitForReview(course.getId()))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void publishFailInvalidCurriculum() {
        Course course = prepareCourse();
        Curriculum curriculum = prepareCurriculumSectionsAndLessons(course);
        coursePublisher.submitForReview(course.getId());
        curriculum.removeLesson(2, 0);

        assertThatThrownBy(() -> coursePublisher.publish(course.getId()))
                .isInstanceOf(ValidationException.class);
    }
}