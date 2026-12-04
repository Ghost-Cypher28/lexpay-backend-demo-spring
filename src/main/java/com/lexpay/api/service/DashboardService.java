package com.lexpay.api.service;

import com.lexpay.api.entity.Bill;
import com.lexpay.api.entity.enums.BillStatus;
import com.lexpay.api.entity.enums.EntityStatus;
import com.lexpay.api.dto.DashboardDtos.ChartResponse;
import com.lexpay.api.dto.DashboardDtos.DashboardResponse;
import com.lexpay.api.dto.DashboardDtos.MonthlyPoint;
import com.lexpay.api.dto.DashboardDtos.TopClient;
import com.lexpay.api.repository.BillRepository;
import com.lexpay.api.repository.ClientRepository;
import com.lexpay.api.repository.LawyerRepository;
import com.lexpay.api.security.CurrentUser;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardService {

    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
    private static final int TREND_MONTHS = 6;

    private final ClientRepository clientRepository;
    private final LawyerRepository lawyerRepository;
    private final BillRepository billRepository;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public DashboardService(ClientRepository clientRepository,
                            LawyerRepository lawyerRepository,
                            BillRepository billRepository,
                            CurrentUser currentUser,
                            DtoMapper mapper) {
        this.clientRepository = clientRepository;
        this.lawyerRepository = lawyerRepository;
        this.billRepository = billRepository;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        Long scope = currentUser.scopeFirmId();
        YearMonth thisMonth = YearMonth.now();
        YearMonth lastMonth = thisMonth.minusMonths(1);

        List<MonthlyPoint> monthly = monthlyTrend(scope);
        Map<BillStatus, Long> byStatus = billsByStatus(scope);

        long thisMonthBills = monthly.isEmpty() ? 0 : monthly.get(monthly.size() - 1).count();
        long lastMonthBills = monthly.size() > 1 ? monthly.get(monthly.size() - 2).count() : 0;
        double growth = growth(lastMonthBills, thisMonthBills);

        List<Bill> recent = billRepository.findRecent(scope, PageRequest.of(0, 5));

        List<TopClient> topClients = billRepository.findTopClients(scope, PageRequest.of(0, 5)).stream()
                .map(row -> new TopClient(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue()))
                .toList();

        return new DashboardResponse(
                clientRepository.countByFirm(scope),
                lawyerRepository.countByFirm(scope),
                lawyerRepository.countByFirmAndStatus(scope, EntityStatus.ACTIVE),
                billRepository.countByFirm(scope),
                thisMonthBills,
                lastMonthBills,
                growth,
                monthly,
                byStatus,
                recent.stream().map(mapper::toBillSummary).toList(),
                topClients
        );
    }

    @Transactional(readOnly = true)
    public ChartResponse chart() {
        Long scope = currentUser.scopeFirmId();
        List<MonthlyPoint> monthly = monthlyTrend(scope);
        return new ChartResponse(
                monthly.stream().map(MonthlyPoint::month).toList(),
                monthly.stream().map(MonthlyPoint::count).toList()
        );
    }

    private List<MonthlyPoint> monthlyTrend(Long scope) {
        YearMonth start = YearMonth.now().minusMonths(TREND_MONTHS - 1L);
        LocalDate from = start.atDay(1);
        List<Bill> bills = billRepository.findFromDate(scope, from);

        Map<YearMonth, Long> counts = new LinkedHashMap<>();
        for (int i = 0; i < TREND_MONTHS; i++) {
            counts.put(start.plusMonths(i), 0L);
        }
        for (Bill bill : bills) {
            if (bill.getBillDate() == null) {
                continue;
            }
            YearMonth key = YearMonth.from(bill.getBillDate());
            if (counts.containsKey(key)) {
                counts.put(key, counts.get(key) + 1);
            }
        }

        List<MonthlyPoint> points = new ArrayList<>();
        counts.forEach((month, count) ->
                points.add(new MonthlyPoint(month.atDay(1).format(MONTH_LABEL), count)));
        return points;
    }

    private Map<BillStatus, Long> billsByStatus(Long scope) {
        Map<BillStatus, Long> byStatus = new EnumMap<>(BillStatus.class);
        for (BillStatus status : BillStatus.values()) {
            byStatus.put(status, 0L);
        }
        for (Object[] row : billRepository.countGroupedByStatus(scope)) {
            byStatus.put((BillStatus) row[0], ((Number) row[1]).longValue());
        }
        return byStatus;
    }

    private double growth(long previous, long current) {
        if (previous == 0) {
            return current > 0 ? 100.0 : 0.0;
        }
        BigDecimal value = BigDecimal.valueOf(current - previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(previous), 2, RoundingMode.HALF_UP);
        return value.doubleValue();
    }
}
