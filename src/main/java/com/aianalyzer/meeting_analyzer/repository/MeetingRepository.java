package com.aianalyzer.meeting_analyzer.repository;


import com.aianalyzer.meeting_analyzer.model.Meeting;
import com.aianalyzer.meeting_analyzer.model.Meeting.MeetingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    List<Meeting> findByStatus(MeetingStatus status);

    List<Meeting> findByTitleContainingIgnoreCase(String keyword);

    Long countByStatus(MeetingStatus status);
}
