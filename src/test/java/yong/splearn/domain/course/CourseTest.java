package yong.splearn.domain.course;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.instancio.Instancio;
import org.instancio.Select;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import yong.splearn.domain.instructor.Instructor;
import yong.splearn.domain.instructor.InstructorFixture;

class CourseTest {
    Course course;

    @BeforeEach
    void setUp() {
        course = CourseFixture.createCourse();
        this.course.updateInfo(new CourseUpdateInfo(course.getTitle(), "Description"));
    }

    @Test
    void create() {
        Instructor instructor = InstructorFixture.createActiveInstructor();

        Course course = Instancio.of(Course.class)
                                 .ignore(Select.field(Course::getId))
                                 .set(Select.field(Course::getInstructor), instructor)
                                 .set(Select.field(Course::getStatus), CourseStatus.DRAFT)
                                 .create();

        assertThat(course.getInstructor()).isEqualTo(instructor);
        assertThat(course.getTitle()).isNotNull();
        assertThat(course.getStatus()).isEqualTo(CourseStatus.DRAFT);
        assertThat(course.getDetail().getCreatedAt()).isNotNull();
    }

    @Test
    void createFailNotActiveInstructor() {
        Instructor instructor = InstructorFixture.createInstructor();

        assertThatThrownBy(() -> new Course(instructor, "title", null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void submitForReview() {
        course.submitForReview();

        assertThat(course.getStatus()).isEqualTo(CourseStatus.IN_REVIEW);

        assertThatThrownBy(() -> course.submitForReview()).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void submitForReviewFail() {
        Instructor instructor = InstructorFixture.createActiveInstructor();
        Course course = new Course(instructor, "Clean Spring 2", null);
        
        assertThatThrownBy(() -> course.submitForReview())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void publish() {
        course.submitForReview();

        course.publish();

        assertThat(course.getStatus()).isEqualTo(CourseStatus.PUBLISHED);
        assertThat(course.getDetail().getPublishedAt()).isNotNull();

        assertThatThrownBy(() -> course.publish()).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void archive() {
        course.submitForReview();
        course.publish();

        course.archive();

        assertThat(course.getStatus()).isEqualTo(CourseStatus.ARCHIVED);
        assertThat(course.getDetail().getArchivedAt()).isNotNull();

        assertThatThrownBy(() -> course.archive()).isInstanceOf(IllegalStateException.class);
    }
    
    @Test
    void updateInfo() {
        course.updateInfo(new CourseUpdateInfo("Clean Spring 3", "Updated Description"));

        assertThat(course.getTitle()).isEqualTo("Clean Spring 3");
        assertThat(course.getDetail().getDescription()).isEqualTo("Updated Description");
    }
}