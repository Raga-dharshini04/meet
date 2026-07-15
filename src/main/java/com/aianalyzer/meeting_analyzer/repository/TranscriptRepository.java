package com.aianalyzer.meeting_analyzer.repository;

import com.aianalyzer.meeting_analyzer.model.Transcript;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TranscriptRepository extends JpaRepository<Transcript, Long> {

    Optional<Transcript> findByMeetingId(Long meetingId);

    boolean existsByMeetingId(Long meetingId);
}