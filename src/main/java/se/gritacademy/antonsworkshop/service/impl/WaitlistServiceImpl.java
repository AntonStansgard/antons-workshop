package se.gritacademy.antonsworkshop.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.gritacademy.antonsworkshop.model.Booking;
import se.gritacademy.antonsworkshop.model.Equipment;
import se.gritacademy.antonsworkshop.model.User;
import se.gritacademy.antonsworkshop.model.Waitlist;
import se.gritacademy.antonsworkshop.repository.BookingRepository;
import se.gritacademy.antonsworkshop.repository.EquipmentRepository;
import se.gritacademy.antonsworkshop.repository.UserRepository;
import se.gritacademy.antonsworkshop.repository.WaitlistRepository;
import se.gritacademy.antonsworkshop.service.WaitlistService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WaitlistServiceImpl implements WaitlistService {

    private final WaitlistRepository waitlistRepository;
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final BookingRepository bookingRepository;

    @Override
    public Waitlist addToWaitlist(Long userId, Long equipmentId,
                                  LocalDateTime requestedStart, LocalDateTime requestedEnd) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        // Förhindrar dubbletter
        if (waitlistRepository.existsByUserIdAndEquipmentId(userId, equipmentId)) {
            throw new RuntimeException("User is already in the waitlist for this equipment");
        }

        Waitlist wait = new Waitlist();
        wait.setUser(user);
        wait.setEquipment(equipment);
        wait.setRequestedStart(requestedStart);
        wait.setRequestedEnd(requestedEnd);
        wait.setCreatedAt(LocalDateTime.now());

        return waitlistRepository.save(wait);
    }

    @Override
    public void removeFromWaitlist(Long waitlistId) {
        waitlistRepository.deleteById(waitlistId);
    }

    @Override
    public List<Waitlist> getWaitlistForEquipment(Long equipmentId) {
        return waitlistRepository.findByEquipmentIdOrderByCreatedAtAsc(equipmentId);
    }

    @Transactional
    @Override
    public void tryPromoteNextUser(Long equipmentId) {

        List<Waitlist> queue =
                waitlistRepository.findByEquipmentIdOrderByCreatedAtAsc(equipmentId);

        if (queue.isEmpty()) {
            return;
        }

        Waitlist next = queue.get(0);
        Equipment equipment = next.getEquipment();
        LocalDateTime now = LocalDateTime.now();

        // ser till så användaren inte bokar förtidigt
        if (next.getRequestedStart().isAfter(now)) {
            return;
        }

        // Kollar om det finns någon kommande bokning som startar innan user vill ha det
        boolean futureConflict = bookingRepository.hasConflict(
                equipmentId,
                now,
                next.getRequestedStart()
        );

        if (futureConflict) {
            return; // någon annan ska använda verktyget innan nästa i kö
        }

        // Kollar om själva önskade perioden krockar
        boolean conflict = bookingRepository.hasConflict(
                equipmentId,
                next.getRequestedStart(),
                next.getRequestedEnd()
        );

        if (conflict) {
            return;
        }

        // Skapar bokningen (nu >= requestedStart)
        Booking booking = new Booking();
        booking.setUser(next.getUser());
        booking.setEquipment(equipment);
        booking.setStartTime(next.getRequestedStart());
        booking.setEndTime(next.getRequestedEnd());
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(Booking.Status.ACTIVE);

        bookingRepository.save(booking);

        // Markera utrustning som upptagen
        equipment.setAvailable(false);
        equipmentRepository.save(equipment);

        // Ta bort från kö
        waitlistRepository.delete(next);

        System.out.println("AUTO-PROMOTION: User "
                + next.getUser().getUsername()
                + " received a booking for equipment "
                + equipment.getName());
    }

    @Override
    @Transactional
    public void processWaitlist() {

        List<Waitlist> all = waitlistRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        for (Waitlist entry : all) {

            Equipment equipment = entry.getEquipment();
            Long equipmentId = equipment.getId();

            // Bokar inte för tidigt — användaren vill ha det senare
            if (entry.getRequestedStart().isAfter(now)) {
                continue; // för tidigt för denna användare
            }

            // Kollar om någon annan bokning sker innan användaren ska ha den
            boolean futureConflict = bookingRepository.hasConflict(
                    equipmentId,
                    now,
                    entry.getRequestedStart()
            );

            if (futureConflict) {
                continue; // någon ska använda verktyget innan denna användare
            }

            // Kollar konflikt under själva bokningsperioden
            boolean periodConflict = bookingRepository.hasConflict(
                    equipmentId,
                    entry.getRequestedStart(),
                    entry.getRequestedEnd()
            );

            if (periodConflict) {
                continue; // perioden användaren vill ha är upptagen
            }

            // Skapar bokningen (nu >= requestedStart och ingen konflikt)
            Booking booking = new Booking();
            booking.setUser(entry.getUser());
            booking.setEquipment(equipment);
            booking.setStartTime(entry.getRequestedStart());
            booking.setEndTime(entry.getRequestedEnd());
            booking.setCreatedAt(LocalDateTime.now());
            booking.setStatus(Booking.Status.ACTIVE);

            bookingRepository.save(booking);

            // Markerar utrustning som upptagen
            equipment.setAvailable(false);
            equipmentRepository.save(equipment);

            // Ta bort från kö
            waitlistRepository.delete(entry);

            System.out.println("AUTO-PROMOTION (scheduler): User "
                    + entry.getUser().getUsername()
                    + " received booking for equipment "
                    + equipment.getName());
        }
    }
}