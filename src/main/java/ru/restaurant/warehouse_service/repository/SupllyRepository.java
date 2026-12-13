package ru.restaurant.warehouse_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.restaurant.warehouse_service.entity.Supply;

@Repository
public interface SupllyRepository extends JpaRepository<Supply, Long> {
}
