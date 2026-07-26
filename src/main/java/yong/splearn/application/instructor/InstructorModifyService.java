package yong.splearn.application.instructor;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import yong.splearn.application.instructor.provided.InstructorApplication;
import yong.splearn.application.instructor.provided.InstructorApplyRequest;
import yong.splearn.application.instructor.provided.InstructorFinder;
import yong.splearn.application.instructor.required.InstructorRepository;
import yong.splearn.application.member.provided.MemberFinder;
import yong.splearn.domain.instructor.Instructor;
import yong.splearn.domain.member.Member;

@Service
@Transactional
@Validated
@RequiredArgsConstructor
public class InstructorModifyService implements InstructorApplication {
    private final InstructorRepository instructorRepository;
    private final InstructorFinder instructorFinder;
    private final MemberFinder memberFinder;

    @Override
    public Instructor apply(InstructorApplyRequest applyRequest) {
        Member member = memberFinder.find(applyRequest.memberId());

        Instructor instructor = Instructor.apply(member);

        return instructorRepository.save(instructor);
    }

    @Override
    public Instructor approve(Long instructorId) {
        Instructor instructor = instructorFinder.find(instructorId);

        instructor.approve();

        return instructorRepository.save(instructor);
    }

    @Override
    public Instructor reject(Long instructorId) {
        Instructor instructor = instructorFinder.find(instructorId);

        instructor.reject();

        return instructorRepository.save(instructor);
    }
}
