package com.dsa.analyzer.submission;

import com.dsa.analyzer.execution.ExecutionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    @EntityGraph(attributePaths = {"problem", "aiAnalysis"})
    Page<Submission> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"problem", "aiAnalysis"})
    Page<Submission> findByUserIdAndProblemIdOrderByCreatedAtDesc(Long userId, Long problemId, Pageable pageable);

    @EntityGraph(attributePaths = {"problem", "aiAnalysis"})
    @Query("""
        SELECT s FROM Submission s
        WHERE s.user.id = :userId
          AND (:problemId IS NULL OR s.problem.id = :problemId)
          AND (:status IS NULL OR s.status = :status)
          AND (:dateFrom IS NULL OR s.createdAt >= :dateFrom)
          AND (:dateTo IS NULL OR s.createdAt <= :dateTo)
    """)
    Page<Submission> findFilteredSubmissions(
            @Param("userId") Long userId,
            @Param("problemId") Long problemId,
            @Param("status") ExecutionStatus status,
            @Param("dateFrom") Instant dateFrom,
            @Param("dateTo") Instant dateTo,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"problem", "aiAnalysis", "results", "results.testCase"})
    Optional<Submission> findWithDetailsById(Long id);

    Optional<Submission> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    @Query("SELECT COUNT(DISTINCT s.problem.id) FROM Submission s WHERE s.user.id = :userId AND s.status = com.dsa.analyzer.execution.ExecutionStatus.ACCEPTED")
    long countDistinctProblemsSolvedByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(s) FROM Submission s WHERE s.user.id = :userId AND s.status = com.dsa.analyzer.execution.ExecutionStatus.ACCEPTED")
    long countAcceptedSubmissionsByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT s.problem.id FROM Submission s WHERE s.user.id = :userId AND s.status = com.dsa.analyzer.execution.ExecutionStatus.ACCEPTED")
    List<Long> findDistinctSolvedProblemIdsByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT p.difficulty, COUNT(DISTINCT p.id)
        FROM Submission s JOIN s.problem p
        WHERE s.user.id = :userId AND s.status = com.dsa.analyzer.execution.ExecutionStatus.ACCEPTED
        GROUP BY p.difficulty
    """)
    List<Object[]> countSolvedByDifficultyForUser(@Param("userId") Long userId);

    @Query("SELECT s.createdAt FROM Submission s WHERE s.user.id = :userId AND s.createdAt >= :since ORDER BY s.createdAt ASC")
    List<Instant> findSubmissionDatesByUserIdSince(@Param("userId") Long userId, @Param("since") Instant since);

    @Query("SELECT s.createdAt FROM Submission s WHERE s.user.id = :userId ORDER BY s.createdAt ASC")
    List<Instant> findAllSubmissionDatesByUserId(@Param("userId") Long userId);
}
