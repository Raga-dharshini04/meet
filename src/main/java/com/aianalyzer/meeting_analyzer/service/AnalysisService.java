package com.aianalyzer.meeting_analyzer.service;

import com.aianalyzer.meeting_analyzer.model.AnalysisResult;
import com.aianalyzer.meeting_analyzer.model.Meeting;
import com.aianalyzer.meeting_analyzer.model.Meeting.MeetingStatus;
import com.aianalyzer.meeting_analyzer.model.Transcript;
import com.aianalyzer.meeting_analyzer.repository.AnalysisResultRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.*;

@Service
public class AnalysisService {

    private final AnalysisResultRepository analysisResultRepository;
    private final MeetingService meetingService;
    private final TranscriptionService transcriptionService;

    public AnalysisService(
            AnalysisResultRepository analysisResultRepository,
            MeetingService meetingService,
            TranscriptionService transcriptionService) {
        this.analysisResultRepository = analysisResultRepository;
        this.meetingService = meetingService;
        this.transcriptionService = transcriptionService;
    }

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    public AnalysisResult analyzeMeeting(Long meetingId) throws Exception {

        Meeting meeting = meetingService.getMeetingEntity(meetingId);
        Transcript transcript = transcriptionService.getTranscriptByMeetingId(meetingId);

        if (transcript.getContent() == null || transcript.getContent().isEmpty()) {
            throw new RuntimeException("Transcript is empty — cannot analyze");
        }

   
        meetingService.updateMeetingStatus(meetingId, MeetingStatus.ANALYZING);

 
        AnalysisResult result = new AnalysisResult();
        result.setMeeting(meeting);

        try {
            String transcriptText = transcript.getContent();

        
            System.out.println("Generating summary...");
            result.setSummary((buildSummaryPrompt(transcriptText)));

            System.out.println("Extracting action items...");
            result.setActionItems((buildActionItemsPrompt(transcriptText)));

            System.out.println("Extracting key decisions...");
            result.setKeyDecisions((buildDecisionsPrompt(transcriptText)));

            System.out.println("Detecting themes...");
            result.setDiscussionThemes((buildThemesPrompt(transcriptText)));

            System.out.println("Generating recommendations...");
            result.setFollowUpRecommendations((buildRecommendationsPrompt(transcriptText)));

            System.out.println("Extracting keywords...");
            result.setKeywords((buildKeywordsPrompt(transcriptText)));

            System.out.println("Analyzing sentiment...");
            String sentimentResponse = (buildSentimentPrompt(transcriptText));
            parseSentiment(sentimentResponse, result);

            AnalysisResult savedResult = analysisResultRepository.save(result);

            meetingService.updateMeetingStatus(meetingId, MeetingStatus.COMPLETED);

            System.out.println("Analysis completed!");
            return savedResult;

        } catch (Exception e) {
            meetingService.updateMeetingStatus(meetingId, MeetingStatus.FAILED);
            throw e;
        }
    }

    private void parseSentiment(String sentimentResponse, AnalysisResult result) {
        try {
            double positive = 0.0, neutral = 0.0, negative = 0.0;

            if (sentimentResponse.contains("positive:")) {
                String val = sentimentResponse.split("positive:")[1].split("\n")[0].trim()
                        .replace("%", "").trim();
                positive = Double.parseDouble(val) / 100;
            }
            if (sentimentResponse.contains("neutral:")) {
                String val = sentimentResponse.split("neutral:")[1].split("\n")[0].trim()
                        .replace("%", "").trim();
                neutral = Double.parseDouble(val) / 100;
            }
            if (sentimentResponse.contains("negative:")) {
                String val = sentimentResponse.split("negative:")[1].split("\n")[0].trim()
                        .replace("%", "").trim();
                negative = Double.parseDouble(val) / 100;
            }

            result.setSentimentPositive(positive);
            result.setSentimentNeutral(neutral);
            result.setSentimentNegative(negative);

            // Determine overall sentiment
            if (positive >= neutral && positive >= negative) {
                result.setOverallSentiment("Positive");
            } else if (negative >= positive && negative >= neutral) {
                result.setOverallSentiment("Negative");
            } else {
                result.setOverallSentiment("Neutral");
            }

        } catch (Exception e) {
            result.setSentimentPositive(0.33);
            result.setSentimentNeutral(0.34);
            result.setSentimentNegative(0.33);
            result.setOverallSentiment("Neutral");
        }
    }

  
    private String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

  
    public AnalysisResult getAnalysisByMeetingId(Long meetingId) {
        return analysisResultRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Analysis not found for meeting: " + meetingId));
    }



    private String buildSummaryPrompt(String transcript) {
        return "You are a meeting analyst. Summarize this meeting transcript in 3-5 clear sentences. "
                + "Focus on the main topics discussed and outcomes.\n\nTranscript:\n" + transcript;
    }

    private String buildActionItemsPrompt(String transcript) {
        return "You are a meeting analyst. Extract all action items from this meeting transcript. "
                + "Format each action item as: '- [Person/Team]: [Action] by [Deadline if mentioned]'. "
                + "If no specific person is mentioned, use 'Team'.\n\nTranscript:\n" + transcript;
    }

    private String buildDecisionsPrompt(String transcript) {
        return "You are a meeting analyst. Extract all key decisions made during this meeting. "
                + "Format each decision as a clear bullet point starting with '-'.\n\nTranscript:\n" + transcript;
    }

    private String buildThemesPrompt(String transcript) {
        return "You are a meeting analyst. Identify the main discussion themes in this meeting transcript. "
                + "List 3-5 themes, each on a new line starting with '-'.\n\nTranscript:\n" + transcript;
    }

    private String buildRecommendationsPrompt(String transcript) {
        return "You are a meeting analyst. Based on this meeting transcript, provide 3-5 follow-up recommendations. "
                + "Format each recommendation starting with '-'.\n\nTranscript:\n" + transcript;
    }

    private String buildKeywordsPrompt(String transcript) {
        return "You are a meeting analyst. Extract the top 10 keywords from this meeting transcript. "
                + "Return them as a comma-separated list only, no explanation.\n\nTranscript:\n" + transcript;
    }

    private String buildSentimentPrompt(String transcript) {
        return "You are a meeting analyst. Analyze the sentiment of this meeting transcript. "
                + "Return ONLY in this exact format:\n"
                + "positive: [number]%\n"
                + "neutral: [number]%\n"
                + "negative: [number]%\n"
                + "The three numbers must add up to 100.\n\nTranscript:\n" + transcript;
    }
}