package com.flowpay.distribution.repository;

import com.flowpay.distribution.model.Agent;
import com.flowpay.distribution.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {

    List<Agent> findByTeam(Team team);

    @Query("SELECT a FROM Agent a LEFT JOIN FETCH a.activeAttendances WHERE a.team = :team")
    List<Agent> findByTeamWithAttendances(@Param("team") Team team);

    @Query("SELECT a FROM Agent a LEFT JOIN FETCH a.activeAttendances LEFT JOIN FETCH a.team")
    List<Agent> findAllWithAttendances();
}
