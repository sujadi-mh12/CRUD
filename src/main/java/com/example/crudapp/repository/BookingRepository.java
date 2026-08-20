package com.example.crudapp.repository;

import com.example.crudapp.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerName(String customerName);

    List<Booking> findByStatus(Booking.BookingStatus status);

    List<Booking> findByCarId(Long carId);
}
