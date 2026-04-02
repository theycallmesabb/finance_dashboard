package com.dashboard.finance.service;

import com.dashboard.finance.dto.DashboardSummary;
import com.dashboard.finance.dto.RecordDto;
import com.dashboard.finance.entity.FinancialRecord;
import com.dashboard.finance.entity.User;
import com.dashboard.finance.repository.FinancialRecordRepository;
import com.dashboard.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public DashboardSummary getDashboardSummary(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<FinancialRecord> allRecords = recordRepository.findAllByUserId(user.getId());

        BigDecimal totalIncome = calculateTotal(allRecords, FinancialRecord.RecordType.INCOME);
        BigDecimal totalExpenses = calculateTotal(allRecords, FinancialRecord.RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> categoryWise = allRecords.stream()
                .collect(Collectors.toMap(
                        FinancialRecord::getCategory,
                        FinancialRecord::getAmount,
                        BigDecimal::add
                ));

        Map<String, BigDecimal> monthlyTrends = allRecords.stream()
                .collect(Collectors.toMap(
                        record -> record.getDate().getYear() + "-" + String.format("%02d", record.getDate().getMonthValue()),
                        FinancialRecord::getAmount,
                        BigDecimal::add,
                        java.util.TreeMap::new // To keep it sorted by month chronologically if needed, though HashMap is fine
                ));

        List<RecordDto> recent = recordRepository.findTop5ByUserIdOrderByDateDesc(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return DashboardSummary.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .categoryWiseAggregation(categoryWise)
                .monthlyTrends(monthlyTrends)
                .recentTransactions(recent)
                .build();
    }

    private BigDecimal calculateTotal(List<FinancialRecord> records, FinancialRecord.RecordType type) {
        return records.stream()
                .filter(r -> r.getType() == type)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private RecordDto mapToDto(FinancialRecord record) {
        return RecordDto.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .notes(record.getNotes())
                .build();
    }
}
