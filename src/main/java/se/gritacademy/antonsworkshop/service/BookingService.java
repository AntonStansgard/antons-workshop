package se.gritacademy.antonsworkshop.service;

import se.gritacademy.antonsworkshop.model.Booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingService {
    Booking createBooking(Long userId, Long equipmentId,
                          LocalDateTime start, LocalDateTime end);

    Booking cancelBooking(Long bookingId);

    Booking completeBooking(Long bookingId);

    Optional<Booking> findById(Long id);

    List<Booking> findActiveBookingsForEquipment(Long equipmentId);

    List<Booking> findBookingsForUser(Long userId);

    void expireOldBookings();

    boolean hasConflict(Long equipmentId, LocalDateTime start, LocalDateTime end);
}
