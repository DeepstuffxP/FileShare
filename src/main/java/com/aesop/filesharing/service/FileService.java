package com.aesop.filesharing.service;

import com.aesop.filesharing.dto.FileResponse;
import com.aesop.filesharing.model.FileRecord;
import com.aesop.filesharing.model.User;
import com.aesop.filesharing.repository.FileRecordRepository;
import com.aesop.filesharing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRecordRepository fileRecordRepository;
    private final UserRepository userRepository;
    private final S3Service s3Service;

    public FileResponse uploadFile(String email, MultipartFile file, Integer expiryDays) throws IOException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        String fileKey = s3Service.uploadFile(file);

        FileRecord record = new FileRecord();
        record.setFileName(file.getOriginalFilename());
        record.setFileKey(fileKey);
        record.setFileSize(file.getSize());
        record.setFileType(file.getContentType());
        record.setUser(user);

        if (expiryDays != null) {
            record.setExpiresAt(LocalDateTime.now().plusDays(expiryDays));
        }

        FileRecord saved = fileRecordRepository.save(record);
        return toResponse(saved);
    }

    public FileResponse getDownloadUrl(Long id) {
        FileRecord record = fileRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found!"));

        if (record.getExpiresAt() != null && record.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("This file has expired!");
        }

        record.setDownloadCount(record.getDownloadCount() + 1);
        fileRecordRepository.save(record);

        return toResponse(record);
    }

    public List<FileResponse> getMyFiles(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        return fileRecordRepository.findByUser(user)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public void deleteFile(Long id, String email) {
        FileRecord record = fileRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found!"));

        if (!record.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Not your file!");
        }

        s3Service.deleteFile(record.getFileKey());
        fileRecordRepository.delete(record);
    }

    // runs every day at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void deleteExpiredFiles() {
        List<FileRecord> expired = fileRecordRepository.findByExpiresAtBefore(LocalDateTime.now());
        for (FileRecord record : expired) {
            s3Service.deleteFile(record.getFileKey());
            fileRecordRepository.delete(record);
        }
    }

    private FileResponse toResponse(FileRecord record) {
        FileResponse response = new FileResponse();
        response.setId(record.getId());
        response.setFileName(record.getFileName());
        response.setFileType(record.getFileType());
        response.setFileSize(record.getFileSize());
        response.setDownloadCount(record.getDownloadCount());
        response.setExpiresAt(record.getExpiresAt());
        response.setCreatedAt(record.getCreatedAt());
        response.setDownloadUrl(s3Service.generatePresignedUrl(record.getFileKey()));
        return response;
    }
}