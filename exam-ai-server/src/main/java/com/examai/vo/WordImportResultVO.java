package com.examai.vo;

import com.examai.dto.QuestionImportDTO;

import java.util.ArrayList;
import java.util.List;

public class WordImportResultVO {

    private int total;
    private int successCount;
    private int failedCount;
    private List<QuestionImportDTO> imported = new ArrayList<>();
    private List<String> errors = new ArrayList<>();

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(int failedCount) {
        this.failedCount = failedCount;
    }

    public List<QuestionImportDTO> getImported() {
        return imported;
    }

    public void setImported(List<QuestionImportDTO> imported) {
        this.imported = imported;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
