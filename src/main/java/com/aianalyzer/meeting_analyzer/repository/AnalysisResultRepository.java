package com.aianalyzer.meeting_analyzer.repository;

import com.aianalyzer.meeting_analyzer.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {

    Optional<AnalysisResult> findByMeetingId(Long meetingId);

    boolean existsByMeetingId(Long meetingId);
}