
package com.example.smartsummary.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GitCommit {
    private String id;
    private String message;
    private String authorName;
    private String authorEmail;
    private LocalDateTime committedDate;
    private String branch;
    private String projectName;
}
