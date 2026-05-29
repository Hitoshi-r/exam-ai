package com.examai.service.impl;

import com.examai.config.OcrConfig;
import com.examai.service.OcrService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OcrServiceImpl implements OcrService {

    private final OcrConfig ocrConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OcrServiceImpl(OcrConfig ocrConfig) {
        this.ocrConfig = ocrConfig;
    }

    @Override
    public String recognize(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                ocrConfig.getUrl(),
                requestEntity,
                String.class
        );

        String bodyText = response.getBody();
        if (bodyText == null) {
            return "";
        }

        try {
            JsonNode node = objectMapper.readTree(bodyText);
            if (node.has("text")) {
                return node.path("text").asText();
            }
            if (node.has("data")) {
                return node.path("data").asText();
            }
        } catch (Exception ignored) {
            // OCR 服务也可能直接返回纯文本，这里直接返回原文。
        }

        return bodyText;
    }
}
