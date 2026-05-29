package com.examai.service;

import org.springframework.web.multipart.MultipartFile;

public interface OcrService {

    String recognize(MultipartFile file) throws Exception;

}
