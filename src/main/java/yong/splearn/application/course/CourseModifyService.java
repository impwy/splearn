package yong.splearn.application.course;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.course.provided.CourseCreateRequest;
import yong.splearn.application.course.provided.CourseCreator;
import yong.splearn.application.course.provided.CourseFinder;
import yong.splearn.application.course.provided.CourseInfoUpdateRequest;
import yong.splearn.application.course.required.CourseRepository;
import yong.splearn.application.instructor.provided.InstructorFinder;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.instructor.Instructor;
import yong.splearn.support.stereotype.ValidatedApplicationService;

@ValidatedApplicationService
@RequiredArgsConstructor
public class CourseModifyService implements CourseCreator {
    private final CourseRepository courseRepository;
    private final CourseFinder courseFinder;
    private final InstructorFinder instructorFinder;

    @Override
    public Course create(CourseCreateRequest createRequest) {
        // 1. instructor 찾기
        Instructor instructor = instructorFinder.find(createRequest.instructorId());
        // 2. validate check

        // 3. save
        return null;
    }

    @Override
    public Course updateInfo(Long courseId, CourseInfoUpdateRequest infoUpdateRequest) {
        return null;
    }
}
