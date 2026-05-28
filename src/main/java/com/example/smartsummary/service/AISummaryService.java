
package com.example.smartsummary.service;

import com.example.smartsummary.entity.GitCommit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AISummaryService {

    private final ChatModel chatModel;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public String generateDailySummary(List<GitCommit> commits, LocalDate date) {
        if (commits.isEmpty()) {
            return String.format("【日报】%s\n\n今日无提交记录。", date.format(DATE_FORMATTER));
        }

        String commitMessages = commits.stream()
            .map(c -> String.format("- [%s] %s", c.getProjectName(), c.getMessage()))
            .collect(Collectors.joining("\n"));

        String template = """
            请帮我生成一份技术工作日报。
            日期：{date}
            今日提交记录：
            {commit_messages}
            
            请按照以下格式输出日报：
            【日报】{date}
            
            一、完成事项
            - 分点列出今日完成的工作内容
            
            二、遇到的问题与解决方案（如有）
            - 问题描述
            - 解决方案
            
            三、明日计划（可选）
            - 计划完成的工作
            
            要求：根据提交信息推断工作内容，语言简洁专业。
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("date", date.format(DATE_FORMATTER));
        params.put("commit_messages", commitMessages);

        return chatModel.call(new PromptTemplate(template, params).create()).getResult().getOutput().getText();
    }

    public String generateWeeklySummary(List<GitCommit> commits, LocalDate startDate, LocalDate endDate) {
        if (commits.isEmpty()) {
            return String.format("【周报】%s ~ %s\n\n本周无提交记录。", startDate.format(DATE_FORMATTER), endDate.format(DATE_FORMATTER));
        }

        Map<String, List<String>> commitsByProject = commits.stream()
            .collect(Collectors.groupingBy(GitCommit::getProjectName,
                Collectors.mapping(GitCommit::getMessage, Collectors.toList())));

        StringBuilder commitMessages = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : commitsByProject.entrySet()) {
            commitMessages.append("项目：").append(entry.getKey()).append("\n");
            entry.getValue().forEach(msg -> commitMessages.append("  - ").append(msg).append("\n"));
        }

        String template = """
            请帮我生成一份技术工作周报。
            周期：{start_date} ~ {end_date}
            本周提交记录：
            {commit_messages}
            
            请按照以下格式输出周报：
            【周报】{start_date} ~ {end_date}
            
            一、本周工作完成情况
            按项目分类，分点列出完成的工作内容
            
            二、技术难点与解决方案
            - 遇到的技术问题
            - 解决方案
            
            三、团队协作与沟通
            - 与其他团队/成员的协作事项
            
            四、下周工作计划
            - 计划完成的主要任务
            
            要求：根据提交信息归纳总结，语言简洁专业。
            """;

        Map<String, Object> params = new HashMap<>();
        params.put("start_date", startDate.format(DATE_FORMATTER));
        params.put("end_date", endDate.format(DATE_FORMATTER));
        params.put("commit_messages", commitMessages.toString());

        return chatModel.call(new PromptTemplate(template, params).create()).getResult().getOutput().getText();
    }
}
