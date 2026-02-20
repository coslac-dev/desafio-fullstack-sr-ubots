
package com.flowpay.distribution.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "agents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Agent {

    public static final int MAX_SIMULTANEOUS_ATTENDANCES = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @OneToMany(mappedBy = "agent",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY)
    @Builder.Default
    private List<Attendance> activeAttendances = new ArrayList<>();

    public boolean isAvailable() {
        long activeCount = activeAttendances.stream()
                .filter(a -> a.getStatus() == com.flowpay.distribution.enums.AttendanceStatus.IN_PROGRESS)
                .count();
        return activeCount < MAX_SIMULTANEOUS_ATTENDANCES;
    }

    public int getActiveAttendanceCount() {
        return (int) activeAttendances.stream()
                .filter(a -> a.getStatus() == com.flowpay.distribution.enums.AttendanceStatus.IN_PROGRESS)
                .count();
    }
}
