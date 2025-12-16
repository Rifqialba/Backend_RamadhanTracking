package com.alba.ramadantrackerapi.repository;

import com.alba.ramadantrackerapi.entity.FastingRecord;
import com.alba.ramadantrackerapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FastingRepository extends JpaRepository<FastingRecord, Long> {
    Optional<FastingRecord> findByUserAndFastingDate(User user, LocalDate date);
    List<FastingRecord> findByUser(User user);
    long countByUserAndIsFastingTrue(User user);
}