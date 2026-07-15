package com.aianalyzer.meeting_analyzer.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "analysis_results")
public class AnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "meeting_id", nullable = false)
    private Meeting meeting;

    @Column(columnDefinition = "LONGTEXT")
    private String summary;

    @Column(name = "action_items", columnDefinition = "LONGTEXT")
    private String actionItems;

    @Column(name = "key_decisions", columnDefinition = "LONGTEXT")
    private String keyDecisions;

    @Column(name = "discussion_themes", columnDefinition = "LONGTEXT")
    private String discussionThemes;

    @Column(name = "follow_up_recommendations", columnDefinition = "LONGTEXT")
    private String followUpRecommendations;

    @Column(name = "keywords", columnDefinition = "LONGTEXT")
    private String keywords;

    @Column(name = "sentiment_positive")
    private Double sentimentPositive;

    @Column(name = "sentiment_neutral")
    private Double sentimentNeutral;

    @Column(name = "sentiment_negative")
    private Double sentimentNegative;

    @Column(name = "overall_sentiment")
    private String overallSentiment;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
