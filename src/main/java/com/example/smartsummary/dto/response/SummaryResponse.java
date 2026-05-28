
package com.example.smartsummary.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SummaryResponse {
    private String type;
    private LocalDateTime periodStart;
    private LocalDateTime periodEnd;
    private Integer commitCount;
    private Integer projectCount;
    private String summary;
    private List<String> commitMessages;
}
