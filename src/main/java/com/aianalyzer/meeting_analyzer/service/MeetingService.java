package com.aianalyzer.meeting_analyzer.service;

import com.aianalyzer.meeting_analyzer.dto.MeetingDTO;
import com.aianalyzer.meeting_analyzer.model.Meeting;
import com.aianalyzer.meeting_analyzer.model.Meeting.MeetingStatus;
import com.aianalyzer.meeting_analyzer.repository.MeetingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class MeetingService {

    private final MeetingRepository meetingRepository;

    public MeetingService(MeetingRepository meetingRepository) {
        this.meetingRepository = meetingRepository;
    }

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    public List<MeetingDTO> getAllMeetings() {
        return meetingRepository.findAll()
                .stream()
                .map(MeetingDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public MeetingDTO getMeetingById(Long id) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found with id: " + id));
        return MeetingDTO.fromEntity(meeting);
    }

    public MeetingDTO uploadMeeting(String title, MultipartFile file) throws IOException {
        String fileType = file.getContentType();
        if (!isValidFileType(fileType)) {
            throw new RuntimeException("Invalid file type. Allowed: MP3, WAV, M4A, MP4, MOV");
        }

        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFileName = file.getOriginalFilename();
        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName;
        Path filePath = uploadPath.resolve(uniqueFileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        Meeting meeting = new Meeting();
        meeting.setTitle(title);
        meeting.setFileName(originalFileName);
        meeting.setFilePath(filePath.toString());
        meeting.setFileSize(file.getSize());
        meeting.setFileType(fileType);
        meeting.setStatus(MeetingStatus.UPLOADED);

        Meeting savedMeeting = meetingRepository.save(meeting);
        return MeetingDTO.fromEntity(savedMeeting);
    }

    public void deleteMeeting(Long id) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found with id: " + id));
        try {
            Path filePath = Paths.get(meeting.getFilePath());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Could not delete file: " + e.getMessage());
        }
        meetingRepository.delete(meeting);
    }

    public Map<String, Long> getMeetingStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", meetingRepository.count());
        stats.put("uploaded", meetingRepository.countByStatus(MeetingStatus.UPLOADED));
        stats.put("completed", meetingRepository.countByStatus(MeetingStatus.COMPLETED));
        stats.put("failed", meetingRepository.countByStatus(MeetingStatus.FAILED));
        return stats;
    }

    private boolean isValidFileType(String fileType) {
        return fileType != null && (
                fileType.equals("audio/mpeg") ||
                fileType.equals("audio/wav") ||
                fileType.equals("audio/x-m4a") ||
                fileType.equals("audio/mp4") ||
                fileType.equals("video/mp4") ||
                fileType.equals("video/quicktime")
        );
    }

    public Meeting updateMeetingStatus(Long id, MeetingStatus status) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found with id: " + id));
        meeting.setStatus(status);
        return meetingRepository.save(meeting);
    }

    public Meeting getMeetingEntity(Long id) {
        return meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found with id: " + id));
    }
}