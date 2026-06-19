package com.example.demo.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    String upload(MultipartFile file);

    String getFilePath(String filename);
}
