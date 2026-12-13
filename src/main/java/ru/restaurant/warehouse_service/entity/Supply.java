package ru.restaurant.warehouse_service.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supply {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "supply_number", nullable = false, unique = true)
    private String supply_number;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAT;
}
