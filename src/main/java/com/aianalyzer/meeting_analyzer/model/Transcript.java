package com.aianalyzer.meeting_analyzer.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "transcripts")
public class Transcript {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "meeting_id", nullable = false)
    private Meeting meeting;

    @Column(columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "reading_time_minutes")
    private Integer readingTimeMinutes;

    @Column(name = "assemblyai_id")
    private String assemblyAiId;

    @Enumerated(EnumType.STRING)
    private TranscriptStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = TranscriptStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum TranscriptStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
}