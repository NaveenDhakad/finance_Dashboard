package com.finance.dashboard.dtos.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private Map<String, BigDecimal> incomeByCategory;
    private Map<String, BigDecimal> expenseByCategory;
    private List<MonthlyTrendEntry> monthlyTrends;
    private List<FinancialRecordResponse> recentActivity;

    @Data
    @Builder
    public static class MonthlyTrendEntry {
        private String month;
        private BigDecimal totalIncome;
        private BigDecimal totalExpenses;
        private BigDecimal net;
    }
}
