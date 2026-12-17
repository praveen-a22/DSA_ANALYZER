package com.dsa.analyzer.problem;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long>, JpaSpecificationExecutor<Problem> {

    Optional<Problem> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("SELECT p.difficulty, COUNT(p) FROM Problem p GROUP BY p.difficulty")
    List<Object[]> countTotalByDifficulty();

    @Query("SELECT p.id, p.tags FROM Problem p")
    List<Object[]> findAllIdAndTags();

    @Query("""
        SELECT p FROM Problem p
        WHERE p.id NOT IN (
            SELECT DISTINCT s.problem.id FROM Submission s
            WHERE s.user.id = :userId AND s.status = com.dsa.analyzer.execution.ExecutionStatus.ACCEPTED
        )
        ORDER BY p.id ASC
    """)
    List<Problem> findUnsolvedProblemsForUser(@Param("userId") Long userId, Pageable pageable);
}
