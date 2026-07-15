package com.aianalyzer.meeting_analyzer.dto;

import com.aianalyzer.meeting_analyzer.model.Meeting.MeetingStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MeetingDTO {

    private Long id;
    private String title;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private MeetingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MeetingDTO fromEntity(com.aianalyzer.meeting_analyzer.model.Meeting meeting) {
        MeetingDTO dto = new MeetingDTO();
        dto.setId(meeting.getId());
        dto.setTitle(meeting.getTitle());
        dto.setFileName(meeting.getFileName());
        dto.setFileSize(meeting.getFileSize());
        dto.setFileType(meeting.getFileType());
        dto.setStatus(meeting.getStatus());
        dto.setCreatedAt(meeting.getCreatedAt());
        dto.setUpdatedAt(meeting.getUpdatedAt());
        return dto;
    }
}