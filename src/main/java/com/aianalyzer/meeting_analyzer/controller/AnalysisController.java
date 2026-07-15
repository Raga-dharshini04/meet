package com.aianalyzer.meeting_analyzer.controller;

import com.aianalyzer.meeting_analyzer.dto.AnalysisDTO;
import com.aianalyzer.meeting_analyzer.model.AnalysisResult;
import com.aianalyzer.meeting_analyzer.service.AnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze/{meetingId}")
    public ResponseEntity<?> analyzeMeeting(@PathVariable Long meetingId) {
        try {
            AnalysisResult result = analysisService.analyzeMeeting(meetingId);
            AnalysisDTO dto = AnalysisDTO.fromEntity(result);
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{meetingId}")
    public ResponseEntity<?> getAnalysis(@PathVariable Long meetingId) {
        try {
            AnalysisResult result = analysisService.getAnalysisByMeetingId(meetingId);
            AnalysisDTO dto = AnalysisDTO.fromEntity(result);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}