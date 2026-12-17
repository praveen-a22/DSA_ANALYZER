package com.dsa.analyzer.dashboard;

import com.dsa.analyzer.analysis.AiAnalysisRepository;
import com.dsa.analyzer.dashboard.dto.DailyActivityDto;
import com.dsa.analyzer.dashboard.dto.DashboardStatsResponse;
import com.dsa.analyzer.dashboard.dto.DifficultyStatDto;
import com.dsa.analyzer.dashboard.dto.MistakeStatDto;
import com.dsa.analyzer.dashboard.dto.SuggestedProblemDto;
import com.dsa.analyzer.dashboard.dto.TagStatDto;
import com.dsa.analyzer.problem.Difficulty;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.problem.ProblemRepository;
import com.dsa.analyzer.submission.Submission;
import com.dsa.analyzer.submission.SubmissionRepository;
import com.dsa.analyzer.submission.dto.SubmissionSummaryResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final AiAnalysisRepository aiAnalysisRepository;

    public DashboardService(SubmissionRepository submissionRepository,
                            ProblemRepository problemRepository,
                            AiAnalysisRepository aiAnalysisRepository) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
    }

    /**
     * Efficiently aggregates dashboard metrics for a user using database indices and projections.
     */
    @Transactional(readOnly = true)
    public DashboardStatsResponse getStatsForUser(Long userId) {
        // 1. High-level metric counts
        long totalSubmissions = submissionRepository.countByUserId(userId);
        long problemsSolved = submissionRepository.countDistinctProblemsSolvedByUserId(userId);
        long totalProblems = problemRepository.count();
        long acceptedSubmissions = submissionRepository.countAcceptedSubmissionsByUserId(userId);

        double acceptanceRate = totalSubmissions > 0
                ? Math.round(((double) acceptedSubmissions * 100.0 / totalSubmissions) * 10.0) / 10.0
                : 0.0;

        // 2. Solved vs Total by Difficulty (EASY, MEDIUM, HARD)
        List<DifficultyStatDto> solvedByDifficulty = calculateDifficultyBreakdown(userId);

        // 3. Solved vs Total by Tag
        List<TagStatDto> solvedByTag = calculateTagBreakdown(userId);

        // 4. Activity per day for the last 30 days (continuous timeline)
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        List<DailyActivityDto> submissionsPerDay = calculate30DayActivity(userId, today);

        // 5. Streaks (current and longest consecutive active days)
        List<Instant> allSubmissionDates = submissionRepository.findAllSubmissionDatesByUserId(userId);
        Set<LocalDate> activeDays = new TreeSet<>();
        for (Instant inst : allSubmissionDates) {
            activeDays.add(inst.atZone(ZoneOffset.UTC).toLocalDate());
        }
        int currentStreak = calculateCurrentStreak(activeDays, today);
        int longestStreak = calculateLongestStreak(activeDays);

        // 6. Recent Activity (last 10 submissions via entity graph)
        List<SubmissionSummaryResponse> recentActivity = submissionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, 10))
                .getContent()
                .stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());

        // 7. Common mistake patterns identified by AI
        List<MistakeStatDto> commonMistakes = new ArrayList<>();
        List<Object[]> mistakeRows = aiAnalysisRepository.findCommonMistakesByUserId(userId, PageRequest.of(0, 5));
        for (Object[] row : mistakeRows) {
            String mistake = (String) row[0];
            Long count = (Long) row[1];
            if (mistake != null && !mistake.isBlank()) {
                commonMistakes.add(new MistakeStatDto(mistake, count));
            }
        }

        // 8. Continue Practicing: suggested first unsolved problem
        SuggestedProblemDto suggestedProblem = findSuggestedProblem(userId);

        return DashboardStatsResponse.builder()
                .totalSubmissions(totalSubmissions)
                .problemsSolved(problemsSolved)
                .totalProblems(totalProblems)
                .acceptanceRate(acceptanceRate)
                .solvedByDifficulty(solvedByDifficulty)
                .solvedByTag(solvedByTag)
                .submissionsPerDay(submissionsPerDay)
                .currentStreak(currentStreak)
                .longestStreak(longestStreak)
                .recentActivity(recentActivity)
                .commonMistakes(commonMistakes)
                .suggestedProblem(suggestedProblem)
                .build();
    }

    private List<DifficultyStatDto> calculateDifficultyBreakdown(Long userId) {
        Map<String, Long> totalMap = new LinkedHashMap<>();
        totalMap.put("EASY", 0L);
        totalMap.put("MEDIUM", 0L);
        totalMap.put("HARD", 0L);

        for (Object[] row : problemRepository.countTotalByDifficulty()) {
            Difficulty diff = (Difficulty) row[0];
            Long count = (Long) row[1];
            if (diff != null) {
                totalMap.put(diff.name(), count);
            }
        }

        Map<String, Long> solvedMap = new LinkedHashMap<>();
        solvedMap.put("EASY", 0L);
        solvedMap.put("MEDIUM", 0L);
        solvedMap.put("HARD", 0L);

        for (Object[] row : submissionRepository.countSolvedByDifficultyForUser(userId)) {
            Difficulty diff = (Difficulty) row[0];
            Long count = (Long) row[1];
            if (diff != null) {
                solvedMap.put(diff.name(), count);
            }
        }

        List<DifficultyStatDto> result = new ArrayList<>();
        for (String diff : List.of("EASY", "MEDIUM", "HARD")) {
            result.add(new DifficultyStatDto(diff, solvedMap.get(diff), totalMap.get(diff)));
        }
        return result;
    }

    private List<TagStatDto> calculateTagBreakdown(Long userId) {
        Set<Long> solvedProblemIds = new HashSet<>(submissionRepository.findDistinctSolvedProblemIdsByUserId(userId));
        List<Object[]> problemTags = problemRepository.findAllIdAndTags();

        Map<String, Long> tagTotalMap = new HashMap<>();
        Map<String, Long> tagSolvedMap = new HashMap<>();

        for (Object[] row : problemTags) {
            Long pId = (Long) row[0];
            String tagsString = (String) row[1];
            if (tagsString != null && !tagsString.isBlank()) {
                String[] tags = tagsString.split(",");
                for (String t : tags) {
                    String cleanTag = t.trim();
                    if (!cleanTag.isEmpty()) {
                        tagTotalMap.put(cleanTag, tagTotalMap.getOrDefault(cleanTag, 0L) + 1);
                        if (solvedProblemIds.contains(pId)) {
                            tagSolvedMap.put(cleanTag, tagSolvedMap.getOrDefault(cleanTag, 0L) + 1);
                        }
                    }
                }
            }
        }

        return tagTotalMap.entrySet().stream()
                .map(e -> new TagStatDto(e.getKey(), tagSolvedMap.getOrDefault(e.getKey(), 0L), e.getValue()))
                .sorted(Comparator.comparingLong(TagStatDto::getTotalCount).reversed()
                        .thenComparing(TagStatDto::getTag))
                .collect(Collectors.toList());
    }

    private List<DailyActivityDto> calculate30DayActivity(Long userId, LocalDate today) {
        LocalDate startDate = today.minusDays(29);
        Instant sinceInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        List<Instant> recentInstants = submissionRepository.findSubmissionDatesByUserIdSince(userId, sinceInstant);
        Map<LocalDate, Long> dayCounts = new HashMap<>();
        for (Instant inst : recentInstants) {
            LocalDate d = inst.atZone(ZoneOffset.UTC).toLocalDate();
            dayCounts.put(d, dayCounts.getOrDefault(d, 0L) + 1);
        }

        List<DailyActivityDto> timeline = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 29; i >= 0; i--) {
            LocalDate current = today.minusDays(i);
            timeline.add(new DailyActivityDto(current.format(dtf), dayCounts.getOrDefault(current, 0L)));
        }
        return timeline;
    }

    public static int calculateCurrentStreak(Set<LocalDate> activeDays, LocalDate today) {
        if (activeDays == null || activeDays.isEmpty()) {
            return 0;
        }

        int streak = 0;
        LocalDate checkDate = today;

        // If today is not active yet, check yesterday to preserve ongoing streak
        if (!activeDays.contains(checkDate)) {
            checkDate = today.minusDays(1);
            if (!activeDays.contains(checkDate)) {
                return 0;
            }
        }

        while (activeDays.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }

        return streak;
    }

    public static int calculateLongestStreak(Set<LocalDate> activeDays) {
        if (activeDays == null || activeDays.isEmpty()) {
            return 0;
        }

        int maxStreak = 0;
        int currentRunning = 0;
        LocalDate previous = null;

        for (LocalDate date : activeDays) {
            if (previous == null || date.equals(previous.plusDays(1))) {
                currentRunning++;
            } else {
                currentRunning = 1;
            }
            if (currentRunning > maxStreak) {
                maxStreak = currentRunning;
            }
            previous = date;
        }

        return maxStreak;
    }

    private SuggestedProblemDto findSuggestedProblem(Long userId) {
        List<Problem> unsolved = problemRepository.findUnsolvedProblemsForUser(userId, PageRequest.of(0, 1));
        if (unsolved.isEmpty()) {
            return null;
        }
        Problem p = unsolved.get(0);
        List<String> tags = (p.getTags() != null && !p.getTags().isBlank())
                ? Arrays.stream(p.getTags().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList()
                : List.of();
        return new SuggestedProblemDto(p.getId(), p.getTitle(), p.getSlug(), p.getDifficulty(), tags);
    }

    private SubmissionSummaryResponse mapToSummaryResponse(Submission s) {
        return SubmissionSummaryResponse.builder()
                .id(s.getId())
                .problemId(s.getProblem().getId())
                .problemTitle(s.getProblem().getTitle())
                .problemSlug(s.getProblem().getSlug())
                .language(s.getLanguage())
                .status(s.getStatus())
                .executionTimeMs(s.getExecutionTimeMs())
                .memoryUsedKb(s.getMemoryUsedKb())
                .passedTestCases(s.getPassedTestCases())
                .totalTestCases(s.getTotalTestCases())
                .createdAt(s.getCreatedAt())
                .hasAnalysis(s.getAiAnalysis() != null)
                .build();
    }
}
