package com.finance.dashboard.services;

import com.finance.dashboard.dtos.response.DashboardSummaryResponse;
import com.finance.dashboard.dtos.response.FinancialRecordResponse;
import com.finance.dashboard.entities.FinancialRecord;
import com.finance.dashboard.entities.RecordType;
import com.finance.dashboard.repositories.FinancialRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);

    private final FinancialRecordRepository recordRepository;

    public DashboardService(FinancialRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(int recentLimit, int trendMonths) {
        logger.info("Building dashboard summary");

        BigDecimal totalIncome = recordRepository.sumByType(RecordType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> incomeByCategory = buildCategoryMap(RecordType.INCOME);
        Map<String, BigDecimal> expenseByCategory = buildCategoryMap(RecordType.EXPENSE);

        List<DashboardSummaryResponse.MonthlyTrendEntry> trends = buildMonthlyTrends(trendMonths);

        List<FinancialRecord> recent = recordRepository.findRecentActivity(PageRequest.of(0, recentLimit));
        List<FinancialRecordResponse> recentActivity = recent.stream().map(this::toRecordResponse).toList();

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .monthlyTrends(trends)
                .recentActivity(recentActivity)
                .build();
    }

    private Map<String, BigDecimal> buildCategoryMap(RecordType type) {
        List<Object[]> rows = recordRepository.sumByCategory(type);
        Map<String, BigDecimal> map = new HashMap<>();
        for (Object[] row : rows) {
            map.put((String) row[0], (BigDecimal) row[1]);
        }
        return map;
    }

    private List<DashboardSummaryResponse.MonthlyTrendEntry> buildMonthlyTrends(int months) {
        LocalDate startDate = LocalDate.now().minusMonths(months).withDayOfMonth(1);
        List<Object[]> rows = recordRepository.monthlyTrends(startDate);

        Map<String, BigDecimal[]> monthMap = new HashMap<>();
        for (Object[] row : rows) {
            String month = (String) row[0];
            RecordType type = RecordType.valueOf((String) row[1]);
            BigDecimal amount = (BigDecimal) row[2];
            monthMap.computeIfAbsent(month, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (type == RecordType.INCOME) {
                monthMap.get(month)[0] = amount;
            } else {
                monthMap.get(month)[1] = amount;
            }
        }

        return monthMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> DashboardSummaryResponse.MonthlyTrendEntry.builder()
                        .month(e.getKey())
                        .totalIncome(e.getValue()[0])
                        .totalExpenses(e.getValue()[1])
                        .net(e.getValue()[0].subtract(e.getValue()[1]))
                        .build())
                .toList();
    }

    private FinancialRecordResponse toRecordResponse(FinancialRecord record) {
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
