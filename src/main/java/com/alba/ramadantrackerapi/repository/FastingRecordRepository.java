package com.alba.ramadantrackerapi.repository;

import com.alba.ramadantrackerapi.entity.FastingRecord;
import com.alba.ramadantrackerapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FastingRecordRepository extends JpaRepository<FastingRecord, Long> {
    
    // Cari record hari ini untuk user tertentu
    Optional<FastingRecord> findByUserAndFastingDate(User user, LocalDate date);
    
    // Cari semua record user dalam bulan tertentu
    @Query("SELECT f FROM FastingRecord f WHERE f.user = :user " +
           "AND YEAR(f.fastingDate) = :year AND MONTH(f.fastingDate) = :month " +
           "ORDER BY f.fastingDate DESC")
    List<FastingRecord> findByUserAndMonth(User user, int year, int month);
    
    // Hitung total hari puasa user
    @Query("SELECT COUNT(f) FROM FastingRecord f WHERE f.user = :user AND f.isFasting = true")
    Long countByUserAndIsFastingTrue(User user);
    
    // Cek streak (berapa hari berturut-turut puasa)
    @Query(value = """
        WITH dates AS (
            SELECT DISTINCT fasting_date 
            FROM fasting_records 
            WHERE user_id = :userId AND is_fasting = true
            ORDER BY fasting_date DESC
        ),
        grouped AS (
            SELECT fasting_date,
                   DATE_SUB(fasting_date, INTERVAL ROW_NUMBER() OVER (ORDER BY fasting_date) DAY) as grp
            FROM dates
        )
        SELECT COUNT(*) as streak
        FROM grouped
        WHERE grp = (SELECT grp FROM grouped ORDER BY fasting_date DESC LIMIT 1)
        """, nativeQuery = true)
    Integer findCurrentStreak(Long userId);
}