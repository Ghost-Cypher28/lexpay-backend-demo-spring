package com.lexpay.api.dto;

import com.lexpay.api.entity.enums.BillStatus;

import java.util.List;
import java.util.Map;

public final class DashboardDtos {

    private DashboardDtos() {
    }

    public record MonthlyPoint(String month, long count) {
    }

    public record TopClient(Long id, String clientName, long billsCount) {
    }

    public record DashboardResponse(
            long totalClients,
            long totalLawyers,
            long activeLawyers,
            long totalBills,
            long thisMonthBills,
            long lastMonthBills,
            double billsGrowth,
            List<MonthlyPoint> monthlyBills,
            Map<BillStatus, Long> billsByStatus,
            List<BillDtos.BillSummary> recentBills,
            List<TopClient> topClients
    ) {
    }

    public record ChartResponse(
            List<String> labels,
            List<Long> data
    ) {
    }
}
