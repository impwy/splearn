package yong.splearn.application.course;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.course.provided.CourseCreateRequest;
import yong.splearn.application.course.provided.CourseCreator;
import yong.splearn.application.course.provided.CourseFinder;
import yong.splearn.application.course.provided.CourseInfoUpdateRequest;
import yong.splearn.application.course.provided.CoursePublisher;
import yong.splearn.application.course.provided.CourseValidator;
import yong.splearn.application.course.required.CourseRepository;
import yong.splearn.application.course.required.CurriculumCreator;
import yong.splearn.application.instructor.provided.InstructorFinder;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.instructor.Instructor;
import yong.splearn.support.exception.ValidationException;
import yong.splearn.support.stereotype.ValidatedApplicationService;

@ValidatedApplicationService
@RequiredArgsConstructor
public class CourseModifyService implements CourseCreator, CoursePublisher {
    private final CourseRepository courseRepository;
    private final CourseFinder courseFinder;
    private final CourseValidator courseValidator;
    private final InstructorFinder instructorFinder;
    private final CurriculumCreator curriculumCreator;

    @Override
    public Course create(CourseCreateRequest createRequest) throws ValidationException {
        Instructor instructor = instructorFinder.find(createRequest.instructorId());

        courseValidator.validateForCreate(instructor, createRequest);

        Course course = new Course(instructor, createRequest.title(), createRequest.description());

        course = courseRepository.save(course);

        curriculumCreator.createCurriculum(course);

        return course;
    }

    @Override
    public Course updateInfo(Long courseId, CourseInfoUpdateRequest infoUpdateRequest)
            throws ValidationException {
        Course course = courseFinder.find(courseId);

        courseValidator.validateForUpdate(course, infoUpdateRequest);

        course.updateInfo(infoUpdateRequest.toInfo());

        return courseRepository.save(course);
    }

    @Override
    public Course submitForReview(Long courseId) {
        Course course = courseFinder.find(courseId);

        courseValidator.validateForReview(course);

        course.submitForReview();

        return courseRepository.save(course);
    }

    @Override
    public Course publish(Long courseId) {
        Course course = courseFinder.find(courseId);

        courseValidator.validateForPublish(course);

        course.publish();

        return courseRepository.save(course);
    }

    @Override
    public Course archive(Long courseId) {
        Course course = courseFinder.find(courseId);

        courseValidator.validateForArchive(course);

        course.archive();

        return courseRepository.save(course);
    }
}
