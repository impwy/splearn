package yong.splearn.application.course.provided;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import lombok.RequiredArgsConstructor;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.course.CourseFixture;
import yong.splearn.support.stereotype.ApplicationServiceTest;
import yong.splearn.support.test.BaseApplicationServiceTest;

@ApplicationServiceTest
@RequiredArgsConstructor
class CourseCreatorTest extends BaseApplicationServiceTest {
    final CourseCreator courseCreator;

    @Test
    void create() {
        prepareInstructor();

        Course course = courseCreator.create(CourseFixture.createCourseCreateRequest(instructor.getId(), null));

        assertThat(course.getId()).isNotNull();
    }

    @Test
    void updateInfo() {
        prepareInstructor();
        Course course = courseCreator.create(CourseFixture.createCourseCreateRequest(instructor.getId(), null));

        Course updated = courseCreator.updateInfo(course.getId(),
                                                  CourseFixture.createCourseInfoUpdateRequest("Updated", null));

        assertThat(updated.getTitle()).isEqualTo("Updated");

        Course updated2 = courseCreator.updateInfo(course.getId(),
                                                  CourseFixture.createCourseInfoUpdateRequest("UPDATED", "Updated"));

        assertThat(updated2.getTitle()).isEqualTo("UPDATED");
        assertThat(updated2.getDetail().getDescription()).isEqualTo("Updated");
    }
}