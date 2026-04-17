package se.gritacademy.antonsworkshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import se.gritacademy.antonsworkshop.model.Booking;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    //  alla bokningar för en användare
    List<Booking> findBookingsByUserId(Long userId);

    //  aktiva bokningar för ett verktyg
    List<Booking> findByEquipmentIdAndStatus(Long equipmentId, Booking.Status status);

    List<Booking> findByStatusAndEndTimeBefore(
            Booking.Status status,
            LocalDateTime time
    );


    default List<Booking> findActiveBookings(Long equipmentId) {
        return findByEquipmentIdAndStatus(equipmentId, Booking.Status.ACTIVE);
    }

    // Kollar ifall bokningen överlappar
    @Query("""
        SELECT CASE WHEN COUNT(b) > 0 THEN TRUE ELSE FALSE END
        FROM Booking b
        WHERE b.equipment.id = :equipmentId
          AND b.status = se.gritacademy.antonsworkshop.model.Booking.Status.ACTIVE
          AND b.startTime < :end
          AND b.endTime > :start
    """)
    boolean hasConflict(Long equipmentId,
                        LocalDateTime start,
                        LocalDateTime end);
}