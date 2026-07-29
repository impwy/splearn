package yong.splearn.application.enrollment;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.course.provided.CourseFinder;
import yong.splearn.application.enrollment.provided.EnrollRequest;
import yong.splearn.application.enrollment.provided.Enroller;
import yong.splearn.application.enrollment.provided.EnrollmentFinder;
import yong.splearn.application.enrollment.required.EnrollmentRepository;
import yong.splearn.application.member.provided.MemberFinder;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.enrollment.Enrollment;
import yong.splearn.domain.member.Member;
import yong.splearn.support.stereotype.ValidatedApplicationService;

@ValidatedApplicationService
@RequiredArgsConstructor
public class EnrollmentModifyService implements Enroller {
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentFinder enrollmentFinder;
    private final MemberFinder memberFinder;
    private final CourseFinder courseFinder;

    @Override
    public Enrollment enroll(EnrollRequest enrollRequest) {
        Member member = memberFinder.find(enrollRequest.memberId());
        Course course = courseFinder.find(enrollRequest.courseId());

        checkDuplication(member, course);

        Enrollment enrollment = Enrollment.enroll(member, course);

        return enrollmentRepository.save(enrollment);
    }

    private void checkDuplication(Member member, Course course) {
        if (enrollmentRepository.findByMemberIdAndCourseId(member.getId(), course.getId()).isPresent()) {
            throw new IllegalArgumentException("이미 수강중인 강의입니다");
        }
    }

    @Override
    public Enrollment startStudying(Long enrollmentId) {
        Enrollment enrollment = enrollmentFinder.find(enrollmentId);

        enrollment.startStudying();

        return enrollmentRepository.save(enrollment);
    }

    @Override
    public Enrollment complete(Long enrollmentId) {
        Enrollment enrollment = enrollmentFinder.find(enrollmentId);

        enrollment.complete();

        return enrollmentRepository.save(enrollment);
    }
}
