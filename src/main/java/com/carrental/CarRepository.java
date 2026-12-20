package com.carrental;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {
    Optional<Car> findByCompanyIgnoreCaseAndModelIgnoreCase(String company, String model);
    List<Car> findAllByOrderByIdAsc();
}