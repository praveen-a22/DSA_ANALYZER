package com.dsa.analyzer.problem;

import com.dsa.analyzer.common.dto.PageResponse;
import com.dsa.analyzer.common.exception.BadRequestException;
import com.dsa.analyzer.common.exception.ResourceNotFoundException;
import com.dsa.analyzer.problem.dto.CreateProblemRequest;
import com.dsa.analyzer.problem.dto.ProblemDetailResponse;
import com.dsa.analyzer.problem.dto.ProblemSummaryResponse;
import com.dsa.analyzer.problem.dto.UpdateProblemRequest;
import com.dsa.analyzer.testcase.TestCase;
import com.dsa.analyzer.testcase.dto.CreateTestCaseRequest;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProblemService {

    private final ProblemRepository problemRepository;

    public ProblemService(ProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProblemSummaryResponse> getProblems(Difficulty difficulty, String tag, String search, Pageable pageable) {
        Specification<Problem> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (difficulty != null) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }

            if (StringUtils.hasText(tag)) {
                predicates.add(cb.like(cb.lower(root.get("tags")), "%" + tag.trim().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), searchPattern);
                Predicate slugMatch = cb.like(cb.lower(root.get("slug")), searchPattern);
                predicates.add(cb.or(titleMatch, slugMatch));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Problem> page = problemRepository.findAll(spec, pageable);
        Page<ProblemSummaryResponse> summaryPage = page.map(ProblemSummaryResponse::fromProblem);
        return PageResponse.fromPage(summaryPage);
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblemByIdOrSlug(String idOrSlug, boolean includeHidden) {
        Problem problem = findByIdOrSlug(idOrSlug);
        return ProblemDetailResponse.fromProblem(problem, includeHidden);
    }

    @Transactional
    public ProblemDetailResponse createProblem(CreateProblemRequest request) {
        String slug = request.getSlug().trim().toLowerCase().replaceAll("[^a-z0-9-]+", "-");

        if (problemRepository.existsBySlug(slug)) {
            throw new BadRequestException("A problem with this slug already exists: " + slug);
        }

        Problem problem = Problem.builder()
                .title(request.getTitle().trim())
                .slug(slug)
                .description(request.getDescription())
                .difficulty(request.getDifficulty())
                .tags(request.getTags())
                .constraints(request.getConstraints())
                .timeLimitMs(request.getTimeLimitMs())
                .memoryLimitKb(request.getMemoryLimitKb())
                .build();

        if (request.getTestCases() != null) {
            int order = 1;
            for (CreateTestCaseRequest tcReq : request.getTestCases()) {
                TestCase tc = TestCase.builder()
                        .input(tcReq.getInput())
                        .expectedOutput(tcReq.getExpectedOutput())
                        .isSample(tcReq.isSample())
                        .isHidden(tcReq.isHidden())
                        .orderIndex(tcReq.getOrderIndex() > 0 ? tcReq.getOrderIndex() : order++)
                        .build();
                problem.addTestCase(tc);
            }
        }

        Problem saved = problemRepository.save(problem);
        return ProblemDetailResponse.fromProblem(saved, true);
    }

    @Transactional
    public ProblemDetailResponse updateProblem(Long id, UpdateProblemRequest request) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", "id", id));

        problem.setTitle(request.getTitle().trim());
        problem.setDescription(request.getDescription());
        problem.setDifficulty(request.getDifficulty());
        problem.setTags(request.getTags());
        problem.setConstraints(request.getConstraints());
        problem.setTimeLimitMs(request.getTimeLimitMs());
        problem.setMemoryLimitKb(request.getMemoryLimitKb());

        Problem updated = problemRepository.save(problem);
        return ProblemDetailResponse.fromProblem(updated, true);
    }

    @Transactional
    public void deleteProblem(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", "id", id));
        problemRepository.delete(problem);
    }

    @Transactional
    public ProblemDetailResponse addTestCases(Long problemId, List<CreateTestCaseRequest> requests) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem", "id", problemId));

        int nextOrder = problem.getTestCases().size() + 1;
        for (CreateTestCaseRequest req : requests) {
            TestCase tc = TestCase.builder()
                    .input(req.getInput())
                    .expectedOutput(req.getExpectedOutput())
                    .isSample(req.isSample())
                    .isHidden(req.isHidden())
                    .orderIndex(req.getOrderIndex() > 0 ? req.getOrderIndex() : nextOrder++)
                    .build();
            problem.addTestCase(tc);
        }

        Problem updated = problemRepository.save(problem);
        return ProblemDetailResponse.fromProblem(updated, true);
    }

    public Problem findByIdOrSlug(String idOrSlug) {
        try {
            Long id = Long.parseLong(idOrSlug);
            return problemRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Problem", "id", id));
        } catch (NumberFormatException e) {
            return problemRepository.findBySlug(idOrSlug)
                    .orElseThrow(() -> new ResourceNotFoundException("Problem", "slug", idOrSlug));
        }
    }
}
