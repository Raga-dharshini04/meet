package com.aianalyzer.meeting_analyzer.service;

import com.aianalyzer.meeting_analyzer.model.Meeting;
import com.aianalyzer.meeting_analyzer.model.Meeting.MeetingStatus;
import com.aianalyzer.meeting_analyzer.model.Transcript;
import com.aianalyzer.meeting_analyzer.model.Transcript.TranscriptStatus;
import com.aianalyzer.meeting_analyzer.repository.TranscriptRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.net.URI;
import java.net.http.*;
import java.nio.file.Files;
import java.nio.file.Paths;

@Service
public class TranscriptionService {

    private final TranscriptRepository transcriptRepository;
    private final MeetingService meetingService;

    @Value("${assemblyai.api.key}")
    private String assemblyAiApiKey;

    
    public TranscriptionService(TranscriptRepository transcriptRepository, MeetingService meetingService) {
        this.transcriptRepository = transcriptRepository;
        this.meetingService = meetingService;
    }

    private static final String ASSEMBLYAI_UPLOAD_URL = "https://api.assemblyai.com/v2/upload";
    private static final String ASSEMBLYAI_TRANSCRIPT_URL = "https://api.assemblyai.com/v2/transcript";

    
    public Transcript transcribeMeeting(Long meetingId) throws Exception {

        
        Meeting meeting = meetingService.getMeetingEntity(meetingId);

       
        meetingService.updateMeetingStatus(meetingId, MeetingStatus.TRANSCRIBING);

        
        Transcript transcript = new Transcript();
        transcript.setMeeting(meeting);
        transcript.setStatus(TranscriptStatus.PROCESSING);
        transcriptRepository.save(transcript);

        try {
            
            String uploadUrl = uploadFileToAssemblyAI(meeting.getFilePath());
            System.out.println("File uploaded to AssemblyAI: " + uploadUrl);

           
            String transcriptId = requestTranscription(uploadUrl);
            System.out.println("Transcription requested. ID: " + transcriptId);

            
            transcript.setAssemblyAiId(transcriptId);
            transcriptRepository.save(transcript);

           
            String transcriptText = pollForTranscript(transcriptId);
            System.out.println("Transcription completed!");

           
            transcript.setContent(transcriptText);
            transcript.setWordCount(countWords(transcriptText));
            transcript.setReadingTimeMinutes(calculateReadingTime(transcriptText));
            transcript.setStatus(TranscriptStatus.COMPLETED);
            transcriptRepository.save(transcript);

            
            meetingService.updateMeetingStatus(meetingId, MeetingStatus.TRANSCRIBED);

            return transcript;

        } catch (Exception e) {
            transcript.setStatus(TranscriptStatus.FAILED);
            transcriptRepository.save(transcript);
            meetingService.updateMeetingStatus(meetingId, MeetingStatus.FAILED);
            throw e;
        }
    }

    private String uploadFileToAssemblyAI(String filePath) throws Exception {
        byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ASSEMBLYAI_UPLOAD_URL))
                .header("authorization", assemblyAiApiKey)
                .header("Content-Type", "application/octet-stream")
                .POST(HttpRequest.BodyPublishers.ofByteArray(fileBytes))
                .build();

        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to upload file to AssemblyAI: " + response.body());
        }

        String responseBody = response.body();
System.out.println("Upload response: " + responseBody);

int urlStart = responseBody.indexOf("\"upload_url\":\"") + 14;
int urlEnd = responseBody.indexOf("\"", urlStart);
String uploadUrl = responseBody.substring(urlStart, urlEnd).trim();

System.out.println("Extracted upload URL: " + uploadUrl);
return uploadUrl;
    }

    private String requestTranscription(String audioUrl) throws Exception {
    String requestBody = "{\"audio_url\": \"" + audioUrl + "\"}";

    HttpClient client = HttpClient.newHttpClient();
    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ASSEMBLYAI_TRANSCRIPT_URL))
            .header("authorization", assemblyAiApiKey)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

    HttpResponse<String> response = client.send(request,
            HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 200) {
        throw new RuntimeException("Failed to request transcription: " + response.body());
    }

    String responseBody = response.body();
    System.out.println("AssemblyAI response: " + responseBody);

    int idStart = responseBody.indexOf("\"id\":\"") + 6;
    int idEnd = responseBody.indexOf("\"", idStart);
    String transcriptId = responseBody.substring(idStart, idEnd).trim();

    System.out.println("Extracted transcript ID: " + transcriptId);
    return transcriptId;
}

    private String pollForTranscript(String transcriptId) throws Exception {
    HttpClient client = HttpClient.newHttpClient();
    String url = ASSEMBLYAI_TRANSCRIPT_URL + "/" + transcriptId;
    int attempts = 0;

    while (attempts < 40) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("authorization", assemblyAiApiKey)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());

        String responseBody = response.body();

        System.out.println("Poll response: " + 
            responseBody.substring(0, Math.min(500, responseBody.length())));

        if (responseBody.contains("\"status\":\"completed\"")) {
            int textStart = responseBody.indexOf("\"text\":\"") + 8;
            int textEnd = responseBody.lastIndexOf("\"");
            return responseBody.substring(textStart, textEnd);
        } else if (responseBody.contains("\"status\":\"error\"")) {
            System.out.println("AssemblyAI error response: " + responseBody);
            throw new RuntimeException("AssemblyAI transcription failed");
        } else if (responseBody.contains("\"status\":\"processing\"")) {
            System.out.println("Still processing... attempt " + attempts);
        } else if (responseBody.contains("\"status\":\"queued\"")) {
            System.out.println("Queued... attempt " + attempts);
        } else {
            System.out.println("Unknown status at attempt " + attempts);
        }

        attempts++;
        Thread.sleep(5000);
    }

    throw new RuntimeException("Transcription timed out after 40 attempts");
}


    private Integer countWords(String text) {
        if (text == null || text.isEmpty()) return 0;
        return text.trim().split("\\s+").length;
    }

    private Integer calculateReadingTime(String text) {
        int wordCount = countWords(text);
        return Math.max(1, wordCount / 200);
    }

    public Transcript getTranscriptByMeetingId(Long meetingId) {
        return transcriptRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Transcript not found for meeting: " + meetingId));
    }
}