package com.aesop.filesharing.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileResponse {
    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private Long downloadCount;
    private String downloadUrl;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}