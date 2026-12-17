package com.dsa.analyzer.analysis;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiAnalysisRepository extends JpaRepository<AiAnalysis, Long> {

    Optional<AiAnalysis> findBySubmissionId(Long submissionId);

    boolean existsBySubmissionId(Long submissionId);

    @Query("""
        SELECT a.mistakeSummary, COUNT(a)
        FROM AiAnalysis a
        WHERE a.submission.user.id = :userId
          AND a.mistakeSummary IS NOT NULL
          AND TRIM(a.mistakeSummary) != ''
        GROUP BY a.mistakeSummary
        ORDER BY COUNT(a) DESC
    """)
    List<Object[]> findCommonMistakesByUserId(@Param("userId") Long userId, Pageable pageable);
}
