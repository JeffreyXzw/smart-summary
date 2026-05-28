
package com.example.smartsummary.service;

import com.example.smartsummary.config.GitLabConfig;
import com.example.smartsummary.entity.GitCommit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.gitlab4j.api.GitLabApi;
import org.gitlab4j.api.GitLabApiException;
import org.gitlab4j.api.models.Commit;
import org.gitlab4j.api.models.Project;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GitLabService {

    private final GitLabConfig gitLabConfig;

    public List<GitCommit> fetchCommits(LocalDateTime startDate, LocalDateTime endDate, String username) {
        List<GitCommit> commits = new ArrayList<>();
        String targetUsername = (username != null && !username.isEmpty()) ? username : gitLabConfig.getUsername();

        try (GitLabApi gitLabApi = new GitLabApi(gitLabConfig.getUrl(), gitLabConfig.getToken())) {
            List<Project> projects = gitLabApi.getProjectApi().getProjects();
            log.info("Found {} projects for user", projects.size());

            for (Project project : projects) {
                try {
                    List<Commit> projectCommits = gitLabApi.getCommitsApi()
                        .getCommits(project.getId());

                    for (Commit commit : projectCommits) {
                        String commitAuthorEmail = commit.getAuthorEmail();
                        String commitAuthorName = commit.getAuthorName();

                        if ((commitAuthorEmail != null && commitAuthorEmail.contains(targetUsername)) ||
                            (commitAuthorName != null && commitAuthorName.contains(targetUsername))) {
                            LocalDateTime commitDate = commit.getCommittedDate() != null
                                ? commit.getCommittedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                                : LocalDateTime.now();

                            if (!commitDate.isBefore(startDate) && commitDate.isBefore(endDate)) {
                                commits.add(GitCommit.builder()
                                    .id(commit.getId())
                                    .message(commit.getMessage())
                                    .authorName(commitAuthorName)
                                    .authorEmail(commitAuthorEmail)
                                    .committedDate(commitDate)
                                    .projectName(project.getName())
                                    .build());
                            }
                        }
                    }
                } catch (GitLabApiException e) {
                    log.warn("Error fetching commits for project {}: {}", project.getName(), e.getMessage());
                }
            }
            log.info("Found {} commits for user {} between {} and {}", commits.size(), targetUsername, startDate, endDate);

        } catch (GitLabApiException e) {
            log.error("Error connecting to GitLab: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch commits from GitLab", e);
        }
        return commits;
    }
}
