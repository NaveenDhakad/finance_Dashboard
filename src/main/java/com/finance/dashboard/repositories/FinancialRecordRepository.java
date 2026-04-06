package com.finance.dashboard.repositories;

import com.finance.dashboard.entities.FinancialRecord;
import com.finance.dashboard.entities.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    Page<FinancialRecord> findAllByDeletedFalse(Pageable pageable);

    @Query("""
            SELECT r FROM FinancialRecord r
            WHERE r.deleted = false
              AND (:type IS NULL OR r.type = :type)
              AND (:category IS NULL OR LOWER(r.category) = LOWER(:category))
              AND (:startDate IS NULL OR r.recordDate >= :startDate)
              AND (:endDate IS NULL OR r.recordDate <= :endDate)
            """)
    Page<FinancialRecord> findAllWithFilters(
            @Param("type") RecordType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.deleted = false AND r.type = :type")
    BigDecimal sumByType(@Param("type") RecordType type);

    @Query("""
            SELECT r.category, COALESCE(SUM(r.amount), 0)
            FROM FinancialRecord r
            WHERE r.deleted = false AND r.type = :type
            GROUP BY r.category
            ORDER BY SUM(r.amount) DESC
            """)
    List<Object[]> sumByCategory(@Param("type") RecordType type);

    @Query("""
            SELECT FUNCTION('TO_CHAR', r.recordDate, 'YYYY-MM') as month, r.type, COALESCE(SUM(r.amount), 0)
            FROM FinancialRecord r
            WHERE r.deleted = false
              AND r.recordDate >= :startDate
            GROUP BY FUNCTION('TO_CHAR', r.recordDate, 'YYYY-MM'), r.type
            ORDER BY month ASC
            """)
    List<Object[]> monthlyTrends(@Param("startDate") LocalDate startDate);

    @Query("""
            SELECT r FROM FinancialRecord r
            WHERE r.deleted = false
            ORDER BY r.createdAt DESC
            """)
    List<FinancialRecord> findRecentActivity(Pageable pageable);
}
