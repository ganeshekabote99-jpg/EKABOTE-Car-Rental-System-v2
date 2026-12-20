package com.carrental;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.io.ClassPathResource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class CarCatalogInitializer implements ApplicationRunner {
    private final CarRepository cars;
    public CarCatalogInitializer(CarRepository cars) { this.cars = cars; }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        try (var reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("car-catalog.csv").getInputStream(), StandardCharsets.UTF_8))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                // The bundled catalog fields contain no commas or quoted values.
                String[] fields = line.split(",", -1);
                if (fields.length != 5) throw new IllegalStateException("Invalid car catalog row");
                String company = fields[0], model = fields[1];
                if (cars.findByCompanyIgnoreCaseAndModelIgnoreCase(company, model).isPresent()) continue;
                Car car = new Car();
                car.setCompany(company);
                car.setModel(model);
                car.setCategory(fields[2]);
                car.setImage(fields[3]);
                car.setDailyPrice(Long.parseLong(fields[4]));
                cars.save(car);
            }
        }
    }
}