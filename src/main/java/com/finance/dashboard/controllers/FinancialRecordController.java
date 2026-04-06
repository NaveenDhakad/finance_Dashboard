package com.finance.dashboard.controllers;

import com.finance.dashboard.dtos.request.FinancialRecordRequest;
import com.finance.dashboard.dtos.response.ApiResponse;
import com.finance.dashboard.dtos.response.FinancialRecordResponse;
import com.finance.dashboard.entities.RecordType;
import com.finance.dashboard.services.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/records")
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    public FinancialRecordController(FinancialRecordService recordService) {
        this.recordService = recordService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> createRecord(
            @Valid @RequestBody FinancialRecordRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        FinancialRecordResponse record = recordService.createRecord(request, currentUser.getUsername());
        ApiResponse<FinancialRecordResponse> res = ApiResponse.success("Record created successfully", record, HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> getRecordById(@PathVariable Long id) {
        FinancialRecordResponse record = recordService.getRecordById(id);
        ApiResponse<FinancialRecordResponse> res = ApiResponse.success("Record fetched successfully", record, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<FinancialRecordResponse>>> getRecords(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "recordDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Page<FinancialRecordResponse> records = recordService.getRecords(type, category, startDate, endDate, PageRequest.of(page, size, sort));
        ApiResponse<Page<FinancialRecordResponse>> res = ApiResponse.success("Records fetched successfully", records, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody FinancialRecordRequest request) {
        FinancialRecordResponse record = recordService.updateRecord(id, request);
        ApiResponse<FinancialRecordResponse> res = ApiResponse.success("Record updated successfully", record, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        ApiResponse<String> res = ApiResponse.success("Record deleted successfully", "Success", HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }
}
