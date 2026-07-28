package yong.splearn.application.course.required;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.Repository;

import yong.splearn.domain.course.Course;
import yong.splearn.domain.instructor.Instructor;

public interface CourseRepository extends Repository<Course, Long> {
    Course save(Course course);

    Optional<Course> findById(Long id);

    List<Course> findByTitleContaining(String keyword);

    List<Course> findByInstructorId(Long instructorId);

    default List<Course> findByInstructor(Instructor instructor) {
        return findByInstructorId(instructor.getId());
    }

    Optional<Course> findByInstructorAndTitle(Instructor instructor, String title);
}
