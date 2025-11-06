package com.example.controller;

import com.example.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/s3")
@RequiredArgsConstructor
public class S3Controller {

    private final S3Service s3Service;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String key = s3Service.uploadFile(file);
        String url = s3Service.getFileUrl(key);

        Map<String, String> response = new HashMap<>();
        response.put("key", key);
        response.put("url", url);
        response.put("filename", file.getOriginalFilename());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/download/{key}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String key) {
        byte[] fileContent = s3Service.downloadFile(key);
        ByteArrayResource resource = new ByteArrayResource(fileContent);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + key + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(fileContent.length)
                .body(resource);
    }

    @DeleteMapping("/delete/{key}")
    public ResponseEntity<Void> deleteFile(@PathVariable String key) {
        s3Service.deleteFile(key);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/list")
    public ResponseEntity<List<String>> listFiles() {
        List<String> files = s3Service.listFiles();
        return ResponseEntity.ok(files);
    }

    @GetMapping("/url/{key}")
    public ResponseEntity<Map<String, String>> getFileUrl(@PathVariable String key) {
        String url = s3Service.getFileUrl(key);
        Map<String, String> response = new HashMap<>();
        response.put("key", key);
        response.put("url", url);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/exists/{key}")
    public ResponseEntity<Map<String, Boolean>> fileExists(@PathVariable String key) {
        boolean exists = s3Service.fileExists(key);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }
}
