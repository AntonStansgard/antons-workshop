package se.gritacademy.antonsworkshop.service.impl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.gritacademy.antonsworkshop.model.*;
import se.gritacademy.antonsworkshop.repository.BookingRepository;
import se.gritacademy.antonsworkshop.repository.EquipmentRepository;
import se.gritacademy.antonsworkshop.repository.UserRepository;
import se.gritacademy.antonsworkshop.repository.WaitlistRepository;
import se.gritacademy.antonsworkshop.service.BookingService;
import se.gritacademy.antonsworkshop.service.WaitlistService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final WaitlistRepository waitlistRepository;
    private final WaitlistService waitlistService;

    @Override
    public Booking createBooking(Long userId, Long equipmentId,
                                 LocalDateTime start, LocalDateTime end) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        LocalDateTime now = LocalDateTime.now();



        // Blockerar bokning i dåtid

        if (!start.isAfter(now)) {
            throw new RuntimeException("Start tiden måste vara i framtiden");
        }

        if (!end.isAfter(now)) {
            throw new RuntimeException("Sluttiden måste vara i framtiden");
        }

        if (start.isAfter(end) || start.equals(end)) {
            throw new RuntimeException("Invalid booking time (start must be before end)");
        }



        if (!equipment.isAvailable()) {
            throw new RuntimeException("equipment-unavailable");
        }




        //  Kontrollera tidskonflikter,om konflikt -> controller ska lägga i väntelistan

        if (hasConflict(equipmentId, start, end)) {
            throw new RuntimeException("already booked");
        }



        // Certifikatkontroll

        Certificate required = equipment.getRequiredCertificate();
        if (required != null) {
            boolean hasCert = user.getCertificates().stream()
                    .anyMatch(c -> c.getCertificate().getId().equals(required.getId()));

            if (!hasCert) {
                throw new RuntimeException("certificate-missing");
            }
        }



        // Skapar bokningen

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEquipment(equipment);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(Booking.Status.ACTIVE);



        // Markerar verktyget som upptaget

        equipment.setAvailable(false);
        equipmentRepository.save(equipment);


        return bookingRepository.save(booking);
    }

    @Override
    public Booking cancelBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);

        Long equipmentId = booking.getEquipment().getId();

        waitlistService.tryPromoteNextUser(equipmentId);

        updateAvailabilityBasedOnActiveBookings(equipmentId);

        return booking;
    }

    @Override
    public Booking completeBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(Booking.Status.COMPLETED);
        bookingRepository.save(booking);

        Long equipmentId = booking.getEquipment().getId();

        waitlistService.tryPromoteNextUser(equipmentId);

        updateAvailabilityBasedOnActiveBookings(equipmentId);

        return booking;
    }

    @Override
    @Transactional
    public void expireOldBookings() {

        List<Booking> expired = bookingRepository
                .findByStatusAndEndTimeBefore(Booking.Status.ACTIVE, LocalDateTime.now());

        for (Booking booking : expired) {

            booking.setStatus(Booking.Status.COMPLETED);
            bookingRepository.save(booking);

            Long equipmentId = booking.getEquipment().getId();


            updateAvailabilityBasedOnActiveBookings(equipmentId);
        }

        System.out.println("Expired bookings: " + expired.size());
    }

    @Override
    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    @Override
    public List<Booking> findActiveBookingsForEquipment(Long equipmentId) {
        return bookingRepository.findByEquipmentIdAndStatus(equipmentId, Booking.Status.ACTIVE);
    }

    @Override
    public List<Booking> findBookingsForUser(Long userId) {
        return bookingRepository.findBookingsByUserId(userId);
    }

    @Override
    public boolean hasConflict(Long equipmentId, LocalDateTime start, LocalDateTime end) {
        return bookingRepository.hasConflict(equipmentId, start, end);
    }

    /**
     * ⭐ Updates equipment availability depending on whether active bookings exist.
     *    - If admin manually set availability=false, keep it false.
     */
    private void updateAvailabilityBasedOnActiveBookings(Long equipmentId) {

        List<Booking> active = bookingRepository.findByEquipmentIdAndStatus(
                equipmentId, Booking.Status.ACTIVE);

        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        // Finns aktiva bokningar?,otillgänglig
        if (!active.isEmpty()) {
            equipment.setAvailable(false);
        }
        // Inga aktiva bokningar?,tillgänglig igen
        else {
            equipment.setAvailable(true);
        }

        equipmentRepository.save(equipment);
    }
}