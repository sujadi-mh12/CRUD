package com.example.crudapp.service;

import com.example.crudapp.entity.Booking;
import com.example.crudapp.entity.Booking.BookingStatus;
import com.example.crudapp.entity.Car;
import com.example.crudapp.repository.BookingRepository;
import com.example.crudapp.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private BookingService bookingService;

    private Car car;
    private Booking booking;

    @BeforeEach
    void setUp() {
        car = new Car("Toyota", "Camry", 2023, 50.0, true);
        car.setId(1L);

        booking = new Booking();
        booking.setId(1L);
        booking.setCustomerName("John Doe");
        booking.setCar(car);
        booking.setStartDate(LocalDate.of(2026, 9, 1));
        booking.setEndDate(LocalDate.of(2026, 9, 5));
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalPrice(200.0);
    }

    // Test 1: Successfully book an available car
    @Test
    void bookCar_Success() {
        Booking newBooking = new Booking();
        newBooking.setCustomerName("Jane Smith");
        newBooking.setCar(car);
        newBooking.setStartDate(LocalDate.of(2026, 9, 10));
        newBooking.setEndDate(LocalDate.of(2026, 9, 13)); // 3 days

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(carRepository.save(any(Car.class))).thenReturn(car);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.bookCar(newBooking);

        assertEquals("Jane Smith", result.getCustomerName());
        assertEquals(150.0, result.getTotalPrice()); // 3 days * $50/day
        assertEquals(BookingStatus.CONFIRMED, result.getStatus());
        assertFalse(car.isAvailable());
        verify(carRepository).save(car);
        verify(bookingRepository).save(any(Booking.class));
    }

    // Test 2: Booking fails when car is not available
    @Test
    void bookCar_CarNotAvailable_ThrowsException() {
        car.setAvailable(false);

        Booking newBooking = new Booking();
        newBooking.setCar(car);
        newBooking.setStartDate(LocalDate.of(2026, 9, 10));
        newBooking.setEndDate(LocalDate.of(2026, 9, 13));

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> bookingService.bookCar(newBooking));

        assertEquals("Car is not available for booking", exception.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    // Test 3: Successfully cancel a confirmed booking
    @Test
    void cancelBooking_Success() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(carRepository.save(any(Car.class))).thenReturn(car);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.cancelBooking(1L);

        assertEquals(BookingStatus.CANCELLED, result.getStatus());
        assertTrue(car.isAvailable());
        verify(carRepository).save(car);
    }

    // Test 4: Cancel fails when booking is already cancelled
    @Test
    void cancelBooking_AlreadyCancelled_ThrowsException() {
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> bookingService.cancelBooking(1L));

        assertEquals("Booking is already cancelled", exception.getMessage());
        verify(bookingRepository, never()).save(any());
    }

    // Test 5: Booking fails when end date is before start date
    @Test
    void bookCar_InvalidDates_ThrowsException() {
        Booking newBooking = new Booking();
        newBooking.setCar(car);
        newBooking.setStartDate(LocalDate.of(2026, 9, 15));
        newBooking.setEndDate(LocalDate.of(2026, 9, 10)); // end before start

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> bookingService.bookCar(newBooking));

        assertEquals("End date must be after start date", exception.getMessage());
        verify(bookingRepository, never()).save(any());
    }
}
