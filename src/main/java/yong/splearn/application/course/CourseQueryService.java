package yong.splearn.application.course;

import java.util.List;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.course.provided.CourseFinder;
import yong.splearn.application.course.required.CourseRepository;
import yong.splearn.domain.course.Course;
import yong.splearn.support.stereotype.ApplicationService;

@ApplicationService
@RequiredArgsConstructor
public class CourseQueryService implements CourseFinder {
    final CourseRepository courseRepository;

    @Override
    public Course find(Long courseId) {
        return courseRepository.findById(courseId).orElseThrow(
                () -> new IllegalArgumentException("강의를 찾을 수 없습니다 ID: " + courseId)
        );
    }

    @Override
    public List<Course> findByTile(String keyword) {
        return courseRepository.findByTitleContaining(keyword);
    }

    @Override
    public List<Course> findByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId);
    }
}
