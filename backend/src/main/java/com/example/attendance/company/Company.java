package com.example.attendance.company;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    private LocalTime coreTimeStart;

    private LocalTime coreTimeEnd;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal standardWorkingHours = new BigDecimal("8.0");

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal breakHours = new BigDecimal("1.0");

    @Column(columnDefinition = "TEXT")
    private String overtimeCalcRule;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Version
    private Long version;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
