package com.example.crudapp.service;

import com.example.crudapp.entity.Booking;
import com.example.crudapp.entity.Booking.BookingStatus;
import com.example.crudapp.entity.Car;
import com.example.crudapp.repository.BookingRepository;
import com.example.crudapp.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;

    public BookingService(BookingRepository bookingRepository, CarRepository carRepository) {
        this.bookingRepository = bookingRepository;
        this.carRepository = carRepository;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByCustomer(String customerName) {
        return bookingRepository.findByCustomerName(customerName);
    }

    public Booking bookCar(Booking booking) {
        Car car = carRepository.findById(booking.getCar().getId())
                .orElseThrow(() -> new RuntimeException("Car not found with id: " + booking.getCar().getId()));

        if (!car.isAvailable()) {
            throw new RuntimeException("Car is not available for booking");
        }

        // Calculate total price based on number of days
        long days = ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate());
        if (days <= 0) {
            throw new RuntimeException("End date must be after start date");
        }

        booking.setCar(car);
        booking.setTotalPrice(days * car.getPricePerDay());
        booking.setStatus(BookingStatus.CONFIRMED);

        // Mark car as unavailable
        car.setAvailable(false);
        carRepository.save(car);

        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        // Mark car as available again
        Car car = booking.getCar();
        car.setAvailable(true);
        carRepository.save(car);

        return bookingRepository.save(booking);
    }

    public Booking completeBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Only confirmed bookings can be completed");
        }

        booking.setStatus(BookingStatus.COMPLETED);

        // Mark car as available again
        Car car = booking.getCar();
        car.setAvailable(true);
        carRepository.save(car);

        return bookingRepository.save(booking);
    }
}
