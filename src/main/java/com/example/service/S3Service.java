package com.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public String uploadFile(MultipartFile file) {
        try {
            String key = generateFileKey(file.getOriginalFilename());
            
            log.info("Uploading file to S3: {}", key);
            
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest, 
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            log.info("File uploaded successfully to S3: {}", key);
            
            return key;
        } catch (IOException e) {
            log.error("Error uploading file to S3", e);
            throw new RuntimeException("Failed to upload file to S3", e);
        }
    }

    public byte[] downloadFile(String key) {
        try {
            log.info("Downloading file from S3: {}", key);
            
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            byte[] fileContent = s3Client.getObjectAsBytes(getObjectRequest).asByteArray();
            
            log.info("File downloaded successfully from S3: {}", key);
            
            return fileContent;
        } catch (Exception e) {
            log.error("Error downloading file from S3: {}", key, e);
            throw new RuntimeException("Failed to download file from S3", e);
        }
    }

    public void deleteFile(String key) {
        try {
            log.info("Deleting file from S3: {}", key);
            
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            
            log.info("File deleted successfully from S3: {}", key);
        } catch (Exception e) {
            log.error("Error deleting file from S3: {}", key, e);
            throw new RuntimeException("Failed to delete file from S3", e);
        }
    }

    public List<String> listFiles() {
        try {
            log.info("Listing files from S3 bucket: {}", bucketName);
            
            ListObjectsV2Request listObjectsRequest = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .build();

            ListObjectsV2Response listObjectsResponse = s3Client.listObjectsV2(listObjectsRequest);
            
            List<String> keys = listObjectsResponse.contents().stream()
                    .map(S3Object::key)
                    .collect(Collectors.toList());
            
            log.info("Found {} files in S3 bucket", keys.size());
            
            return keys;
        } catch (Exception e) {
            log.error("Error listing files from S3", e);
            throw new RuntimeException("Failed to list files from S3", e);
        }
    }

    public String getFileUrl(String key) {
        try {
            log.info("Generating presigned URL for file: {}", key);
            
            GetUrlRequest getUrlRequest = GetUrlRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            String url = s3Client.utilities().getUrl(getUrlRequest).toString();
            
            log.info("Generated URL for file: {}", key);
            
            return url;
        } catch (Exception e) {
            log.error("Error generating URL for file: {}", key, e);
            throw new RuntimeException("Failed to generate URL for file", e);
        }
    }

    public boolean fileExists(String key) {
        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.headObject(headObjectRequest);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            log.error("Error checking if file exists: {}", key, e);
            throw new RuntimeException("Failed to check if file exists", e);
        }
    }

    private String generateFileKey(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }
}
