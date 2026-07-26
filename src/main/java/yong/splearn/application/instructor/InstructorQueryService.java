package yong.splearn.application.instructor;

import java.util.Optional;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import yong.splearn.application.instructor.provided.InstructorFinder;
import yong.splearn.application.instructor.required.InstructorRepository;
import yong.splearn.domain.instructor.Instructor;

@Service
@Transactional
@RequiredArgsConstructor
public class InstructorQueryService implements InstructorFinder {
    private final InstructorRepository instructorRepository;

    @Override
    public Instructor find(Long instructorId) {
        return instructorRepository.findById(instructorId)
                                   .orElseThrow(() -> new IllegalArgumentException("강사가 없습니다: " + instructorId));
    }

    @Override
    public Optional<Instructor> findByMember(Long memberId) {
        return instructorRepository.findByMemberId(memberId);
    }
}
