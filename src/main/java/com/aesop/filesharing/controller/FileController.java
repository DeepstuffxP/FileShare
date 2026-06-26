package com.aesop.filesharing.controller;


import com.aesop.filesharing.dto.FileResponse;
import com.aesop.filesharing.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor

public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> upload(
            Authentication authentication,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "expiryDays", required = false) Integer expiryDays) throws IOException{
        return ResponseEntity.ok(fileService.uploadFile(authentication.getName(), file, expiryDays));
    }

    @GetMapping("/my")
    public ResponseEntity<List<FileResponse>> getMyFiles(Authentication authentication) {
        return ResponseEntity.ok(fileService.getMyFiles(authentication.getName()));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<FileResponse> download(@PathVariable Long id) {
        return ResponseEntity.ok(fileService.getDownloadUrl(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        fileService.deleteFile(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
    }


