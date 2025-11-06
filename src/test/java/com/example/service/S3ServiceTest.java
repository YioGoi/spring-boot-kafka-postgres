package com.example.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class S3ServiceTest {

    @Mock
    private S3Client s3Client;

    @InjectMocks
    private S3Service s3Service;

    private String bucketName = "test-bucket";

    @BeforeEach
    void setUp() {
        org.springframework.test.util.ReflectionTestUtils.setField(s3Service, "bucketName", bucketName);
    }

    @Test
    void shouldUploadFileSuccessfully() throws IOException {
        // Given
        byte[] content = "test content".getBytes();
        MultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                content
        );

        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());

        // When
        String key = s3Service.uploadFile(file);

        // Then
        assertThat(key).isNotNull();
        assertThat(key).endsWith(".txt");

        ArgumentCaptor<PutObjectRequest> requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(requestCaptor.capture(), any(RequestBody.class));

        PutObjectRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.bucket()).isEqualTo(bucketName);
        assertThat(capturedRequest.key()).isEqualTo(key);
        assertThat(capturedRequest.contentType()).isEqualTo("text/plain");
    }

    @Test
    void shouldThrowExceptionWhenUploadFails() {
        // Given
        MultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenThrow(S3Exception.builder().message("Upload failed").build());

        // When & Then
        assertThatThrownBy(() -> s3Service.uploadFile(file))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to upload file to S3");
    }

    @Test
    void shouldDownloadFileSuccessfully() {
        // Given
        String key = "test-file.txt";
        byte[] expectedContent = "file content".getBytes();
        
        ResponseBytes<GetObjectResponse> responseBytes = ResponseBytes.fromByteArray(
                GetObjectResponse.builder().build(),
                expectedContent
        );

        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class))).thenReturn(responseBytes);

        // When
        byte[] actualContent = s3Service.downloadFile(key);

        // Then
        assertThat(actualContent).isEqualTo(expectedContent);

        ArgumentCaptor<GetObjectRequest> requestCaptor = ArgumentCaptor.forClass(GetObjectRequest.class);
        verify(s3Client).getObjectAsBytes(requestCaptor.capture());

        GetObjectRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.bucket()).isEqualTo(bucketName);
        assertThat(capturedRequest.key()).isEqualTo(key);
    }

    @Test
    void shouldThrowExceptionWhenDownloadFails() {
        // Given
        String key = "non-existent-file.txt";
        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class)))
                .thenThrow(NoSuchKeyException.builder().message("File not found").build());

        // When & Then
        assertThatThrownBy(() -> s3Service.downloadFile(key))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to download file from S3");
    }

    @Test
    void shouldDeleteFileSuccessfully() {
        // Given
        String key = "test-file.txt";
        when(s3Client.deleteObject(any(DeleteObjectRequest.class)))
                .thenReturn(DeleteObjectResponse.builder().build());

        // When
        s3Service.deleteFile(key);

        // Then
        ArgumentCaptor<DeleteObjectRequest> requestCaptor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client).deleteObject(requestCaptor.capture());

        DeleteObjectRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.bucket()).isEqualTo(bucketName);
        assertThat(capturedRequest.key()).isEqualTo(key);
    }

    @Test
    void shouldListFilesSuccessfully() {
        // Given
        S3Object obj1 = S3Object.builder().key("file1.txt").build();
        S3Object obj2 = S3Object.builder().key("file2.txt").build();

        ListObjectsV2Response response = ListObjectsV2Response.builder()
                .contents(Arrays.asList(obj1, obj2))
                .build();

        when(s3Client.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(response);

        // When
        List<String> files = s3Service.listFiles();

        // Then
        assertThat(files).hasSize(2);
        assertThat(files).containsExactly("file1.txt", "file2.txt");

        verify(s3Client).listObjectsV2(any(ListObjectsV2Request.class));
    }

    @Test
    void shouldCheckFileExistsSuccessfully() {
        // Given
        String key = "existing-file.txt";
        when(s3Client.headObject(any(HeadObjectRequest.class)))
                .thenReturn(HeadObjectResponse.builder().build());

        // When
        boolean exists = s3Service.fileExists(key);

        // Then
        assertThat(exists).isTrue();
        verify(s3Client).headObject(any(HeadObjectRequest.class));
    }

    @Test
    void shouldReturnFalseWhenFileDoesNotExist() {
        // Given
        String key = "non-existent-file.txt";
        when(s3Client.headObject(any(HeadObjectRequest.class)))
                .thenThrow(NoSuchKeyException.builder().build());

        // When
        boolean exists = s3Service.fileExists(key);

        // Then
        assertThat(exists).isFalse();
        verify(s3Client).headObject(any(HeadObjectRequest.class));
    }

    @Test
    void shouldGenerateFileUrlSuccessfully() throws Exception {
        // Given
        String key = "test-file.txt";
        String expectedUrl = "https://s3.amazonaws.com/" + bucketName + "/" + key;

        when(s3Client.utilities()).thenReturn(mock(S3Utilities.class));
        when(s3Client.utilities().getUrl(any(GetUrlRequest.class)))
                .thenReturn(java.net.URI.create(expectedUrl).toURL());

        // When
        String url = s3Service.getFileUrl(key);

        // Then
        assertThat(url).isEqualTo(expectedUrl);
    }

    @Test
    void shouldGenerateUniqueFileKeys() throws IOException {
        // Given
        MultipartFile file1 = new MockMultipartFile("file", "test.txt", "text/plain", "content".getBytes());
        MultipartFile file2 = new MockMultipartFile("file", "test.txt", "text/plain", "content".getBytes());

        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());

        // When
        String key1 = s3Service.uploadFile(file1);
        String key2 = s3Service.uploadFile(file2);

        // Then
        assertThat(key1).isNotEqualTo(key2);
        assertThat(key1).endsWith(".txt");
        assertThat(key2).endsWith(".txt");
    }
}
