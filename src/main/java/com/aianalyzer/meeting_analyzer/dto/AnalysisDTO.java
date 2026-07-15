package com.aianalyzer.meeting_analyzer.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AnalysisDTO {

    private Long id;
    private Long meetingId;
    private String summary;
    private String actionItems;
    private String keyDecisions;
    private String discussionThemes;
    private String followUpRecommendations;
    private String keywords;
    private Double sentimentPositive;
    private Double sentimentNeutral;
    private Double sentimentNegative;
    private String overallSentiment;
    private LocalDateTime createdAt;

    public static AnalysisDTO fromEntity(com.aianalyzer.meeting_analyzer.model.AnalysisResult result) {
        AnalysisDTO dto = new AnalysisDTO();
        dto.setId(result.getId());
        dto.setMeetingId(result.getMeeting().getId());
        dto.setSummary(result.getSummary());
        dto.setActionItems(result.getActionItems());
        dto.setKeyDecisions(result.getKeyDecisions());
        dto.setDiscussionThemes(result.getDiscussionThemes());
        dto.setFollowUpRecommendations(result.getFollowUpRecommendations());
        dto.setKeywords(result.getKeywords());
        dto.setSentimentPositive(result.getSentimentPositive());
        dto.setSentimentNeutral(result.getSentimentNeutral());
        dto.setSentimentNegative(result.getSentimentNegative());
        dto.setOverallSentiment(result.getOverallSentiment());
        dto.setCreatedAt(result.getCreatedAt());
        return dto;
    }
}