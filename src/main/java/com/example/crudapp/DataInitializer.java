package com.example.crudapp;

import com.example.crudapp.entity.Car;
import com.example.crudapp.repository.CarRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CarRepository carRepository;

    public DataInitializer(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public void run(String... args) {
        if (carRepository.count() == 0) {
            carRepository.save(new Car("Toyota", "Camry", 2023, 45.00, true));
            carRepository.save(new Car("Honda", "Civic", 2024, 40.00, true));
            carRepository.save(new Car("BMW", "X5", 2022, 95.00, true));
            carRepository.save(new Car("Tesla", "Model 3", 2024, 80.00, true));
            carRepository.save(new Car("Ford", "Mustang", 2023, 70.00, true));
            System.out.println(">> 5 sample cars inserted.");
        }
    }
}
