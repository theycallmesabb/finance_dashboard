package com.dashboard.finance.repository;

import com.dashboard.finance.entity.FinancialRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {
    Page<FinancialRecord> findByUserId(Long userId, Pageable pageable);
    
    List<FinancialRecord> findAllByUserId(Long userId);
    
    List<FinancialRecord> findTop5ByUserIdOrderByDateDesc(Long userId);

    @Query("SELECT r FROM FinancialRecord r WHERE r.user.id = :userId AND " +
           "(:startDate IS NULL OR r.date >= :startDate) AND " +
           "(:endDate IS NULL OR r.date <= :endDate) AND " +
           "(:category IS NULL OR r.category = :category) AND " +
           "(:type IS NULL OR r.type = :type)")
    Page<FinancialRecord> findFilteredRecords(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("category") String category,
            @Param("type") FinancialRecord.RecordType type,
            Pageable pageable);
}
