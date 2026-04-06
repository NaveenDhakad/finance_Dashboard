package com.finance.dashboard.services;

import com.finance.dashboard.dtos.request.FinancialRecordRequest;
import com.finance.dashboard.dtos.response.FinancialRecordResponse;
import com.finance.dashboard.entities.FinancialRecord;
import com.finance.dashboard.entities.RecordType;
import com.finance.dashboard.entities.User;
import com.finance.dashboard.exceptions.IdNotFoundException;
import com.finance.dashboard.exceptions.InvalidFieldPassedException;
import com.finance.dashboard.exceptions.NoRecordAvailableException;
import com.finance.dashboard.repositories.FinancialRecordRepository;
import com.finance.dashboard.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class FinancialRecordService {

    private static final Logger logger = LoggerFactory.getLogger(FinancialRecordService.class);

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public FinancialRecordService(FinancialRecordRepository recordRepository, UserRepository userRepository) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FinancialRecordResponse createRecord(FinancialRecordRequest request, String creatorUsername) {
        logger.info("Creating financial record, type={}, category={}", request.getType(), request.getCategory());
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new IdNotFoundException("Authenticated user not found: " + creatorUsername));
        if (request.getRecordDate().isAfter(LocalDate.now())) {
            throw new InvalidFieldPassedException("Record date cannot be in the future");
        }
        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .recordDate(request.getRecordDate())
                .notes(request.getNotes())
                .createdBy(creator)
                .build();
        return toResponse(recordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public FinancialRecordResponse getRecordById(Long id) {
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new IdNotFoundException("Financial record not found with id: " + id));
        return toResponse(record);
    }

    @Transactional(readOnly = true)
    public Page<FinancialRecordResponse> getRecords(RecordType type, String category,
                                                     LocalDate startDate, LocalDate endDate,
                                                     Pageable pageable) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidFieldPassedException("startDate cannot be after endDate");
        }
        Page<FinancialRecord> page = recordRepository.findAllWithFilters(type, category, startDate, endDate, pageable);
        if (page.isEmpty()) {
            throw new NoRecordAvailableException("No financial records found for the given filters");
        }
        return page.map(this::toResponse);
    }

    @Transactional
    public FinancialRecordResponse updateRecord(Long id, FinancialRecordRequest request) {
        logger.info("Updating financial record id: {}", id);
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new IdNotFoundException("Financial record not found with id: " + id));
        if (request.getRecordDate().isAfter(LocalDate.now())) {
            throw new InvalidFieldPassedException("Record date cannot be in the future");
        }
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory().trim());
        record.setRecordDate(request.getRecordDate());
        record.setNotes(request.getNotes());
        return toResponse(recordRepository.save(record));
    }

    @Transactional
    public void deleteRecord(Long id) {
        logger.info("Soft-deleting financial record id: {}", id);
        FinancialRecord record = recordRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new IdNotFoundException("Financial record not found with id: " + id));
        record.setDeleted(true);
        recordRepository.save(record);
    }

    private FinancialRecordResponse toResponse(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .recordDate(record.getRecordDate())
                .notes(record.getNotes())
                .createdBy(record.getCreatedBy().getUsername())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
