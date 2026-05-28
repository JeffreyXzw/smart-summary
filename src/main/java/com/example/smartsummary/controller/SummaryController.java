
package com.example.smartsummary.controller;

import com.example.smartsummary.dto.response.SummaryResponse;
import com.example.smartsummary.entity.GitCommit;
import com.example.smartsummary.service.AISummaryService;
import com.example.smartsummary.service.GitLabService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final GitLabService gitLabService;
    private final AISummaryService aiSummaryService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @GetMapping("/daily")
    public ResponseEntity<SummaryResponse> getDailySummary(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String username) {

        LocalDate targetDate = (date != null && !date.isEmpty())
            ? LocalDate.parse(date, DATE_FORMATTER)
            : LocalDate.now();

        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime startOfNextDay = targetDate.plusDays(1).atStartOfDay();

        List<GitCommit> commits = gitLabService.fetchCommits(startOfDay, startOfNextDay, username);
        String summary = aiSummaryService.generateDailySummary(commits, targetDate);

        List<String> commitMessages = commits.stream()
            .map(c -> String.format("[%s] %s", c.getProjectName(), c.getMessage()))
            .collect(Collectors.toList());

        SummaryResponse response = SummaryResponse.builder()
            .type("DAILY")
            .periodStart(startOfDay)
            .periodEnd(startOfNextDay)
            .commitCount(commits.size())
            .projectCount((int) commits.stream().map(GitCommit::getProjectName).distinct().count())
            .summary(summary)
            .commitMessages(commitMessages)
            .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/weekly")
    public ResponseEntity<SummaryResponse> getWeeklySummary(
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) String username) {

        int daysToFetch = (days != null && days > 0) ? days : 7;
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(daysToFetch);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atStartOfDay().plusDays(1);

        List<GitCommit> commits = gitLabService.fetchCommits(startDateTime, endDateTime, username);
        String summary = aiSummaryService.generateWeeklySummary(commits, startDate, endDate);

        List<String> commitMessages = commits.stream()
            .map(c -> String.format("[%s] %s", c.getProjectName(), c.getMessage()))
            .collect(Collectors.toList());

        SummaryResponse response = SummaryResponse.builder()
            .type("WEEKLY")
            .periodStart(startDateTime)
            .periodEnd(endDateTime)
            .commitCount(commits.size())
            .projectCount((int) commits.stream().map(GitCommit::getProjectName).distinct().count())
            .summary(summary)
            .commitMessages(commitMessages)
            .build();

        return ResponseEntity.ok(response);
    }
}
