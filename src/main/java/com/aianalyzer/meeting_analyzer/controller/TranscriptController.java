package com.aianalyzer.meeting_analyzer.controller;

import com.aianalyzer.meeting_analyzer.model.Transcript;
import com.aianalyzer.meeting_analyzer.service.TranscriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/transcripts")
public class TranscriptController {

    private final TranscriptionService transcriptionService;

    public TranscriptController(TranscriptionService transcriptionService) {
        this.transcriptionService = transcriptionService;
    }

    @PostMapping("/transcribe/{meetingId}")
    public ResponseEntity<?> transcribeMeeting(@PathVariable Long meetingId) {
        try {
            Transcript transcript = transcriptionService.transcribeMeeting(meetingId);
            return ResponseEntity.ok(Map.of(
                "message", "Transcription completed successfully",
                "meetingId", meetingId,
                "wordCount", transcript.getWordCount(),
                "readingTimeMinutes", transcript.getReadingTimeMinutes(),
                "status", transcript.getStatus().toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{meetingId}")
    public ResponseEntity<?> getTranscript(@PathVariable Long meetingId) {
        try {
            Transcript transcript = transcriptionService.getTranscriptByMeetingId(meetingId);
            return ResponseEntity.ok(Map.of(
                "meetingId", meetingId,
                "content", transcript.getContent(),
                "wordCount", transcript.getWordCount(),
                "readingTimeMinutes", transcript.getReadingTimeMinutes(),
                "status", transcript.getStatus().toString()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}