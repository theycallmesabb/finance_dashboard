package com.dashboard.finance.service;

import com.dashboard.finance.entity.FinancialRecord;
import com.dashboard.finance.entity.User;
import com.dashboard.finance.repository.FinancialRecordRepository;
import com.dashboard.finance.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getDashboardSummary_Success() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        FinancialRecord r1 = new FinancialRecord();
        r1.setId(100L);
        r1.setAmount(new BigDecimal("1000.00"));
        r1.setType(FinancialRecord.RecordType.INCOME);
        r1.setCategory("Salary");
        r1.setDate(LocalDate.now());

        FinancialRecord r2 = new FinancialRecord();
        r2.setId(101L);
        r2.setAmount(new BigDecimal("200.00"));
        r2.setType(FinancialRecord.RecordType.EXPENSE);
        r2.setCategory("Food");
        r2.setDate(LocalDate.now());

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(recordRepository.findAllByUserId(1L)).thenReturn(List.of(r1, r2));
        when(recordRepository.findTop5ByUserIdOrderByDateDesc(1L)).thenReturn(List.of(r1, r2));

        var summary = dashboardService.getDashboardSummary("testuser");

        assertEquals(new BigDecimal("1000.00"), summary.getTotalIncome());
        assertEquals(new BigDecimal("200.00"), summary.getTotalExpenses());
        assertEquals(new BigDecimal("800.00"), summary.getNetBalance());
    }
}
