package com.flowpay.distribution.repository;

import com.flowpay.distribution.enums.AttendanceStatus;
import com.flowpay.distribution.enums.Subject;
import com.flowpay.distribution.model.Agent;
import com.flowpay.distribution.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStatus(AttendanceStatus status);

    List<Attendance> findBySubjectAndStatusOrderByCreatedAtAsc(Subject subject, AttendanceStatus status);

    List<Attendance> findByAgentAndStatus(Agent agent, AttendanceStatus status);

    long countByAgentAndStatus(Agent agent, AttendanceStatus status);

    @Query("SELECT a FROM Attendance a LEFT JOIN FETCH a.customer LEFT JOIN FETCH a.agent WHERE a.status = :status")
    List<Attendance> findByStatusWithDetails(@Param("status") AttendanceStatus status);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.status = :status AND a.subject = :subject")
    long countByStatusAndSubject(@Param("status") AttendanceStatus status, @Param("subject") Subject subject);
}
