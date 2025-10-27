package com.example.sumera.sumera.service;

import com.example.sumera.sumera.entity.FinancialModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Stubbed FinancialModelService — functionality disabled for removal process.
 * Methods return safe defaults (empty lists / null) to avoid runtime usage.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class FinancialModelService {

    public FinancialModel createFinancialModel(FinancialModel financialModel) {
        // Disabled: return null to indicate no creation
        return null;
    }

    public Optional<FinancialModel> getFinancialModelById(Long modelId) {
        return Optional.empty();
    }

    public List<FinancialModel> getAllFinancialModels() {
        return Collections.emptyList();
    }

    public List<FinancialModel> getFinancialModelsByProject(Long projectId) {
        return Collections.emptyList();
    }

    public List<FinancialModel> getFinancialModelsByType(String modelType) {
        return Collections.emptyList();
    }

    public List<FinancialModel> getFinancialModelsByOwner(Long userId) {
        return Collections.emptyList();
    }

    public FinancialModel updateFinancialModel(FinancialModel financialModel) {
        return null;
    }

    public void deleteFinancialModel(Long modelId) {
        // no-op
    }

    public FinancialModel createModel(Long projectId, String modelType, String assumptions,
            String projections, String scenarios) {
        return null;
    }

    public FinancialModel addExpertReview(Long modelId, String expertReview) {
        return null;
    }

    public FinancialModel addValidationResults(Long modelId, String validationResults) {
        return null;
    }
}
