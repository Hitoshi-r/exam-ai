package com.examai.service;

import com.examai.vo.WordImportResultVO;
import org.springframework.web.multipart.MultipartFile;

public interface WordQuestionImportService {

    WordImportResultVO importFromWord(MultipartFile file, String subject, String difficulty, String type) throws Exception;
}
