package se.gritacademy.antonsworkshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.gritacademy.antonsworkshop.model.Equipment;
import se.gritacademy.antonsworkshop.model.User;
import se.gritacademy.antonsworkshop.model.Waitlist;

import java.util.List;


public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {


    List<Waitlist> findByEquipmentIdOrderByCreatedAtAsc(Long equipmentId);

    boolean existsByUserIdAndEquipmentId(Long userId, Long equipmentId);

    // hämta FÖRSTA personen i kön (den som ska få verktyget)
    Waitlist findFirstByEquipmentIdOrderByCreatedAtAsc(Long equipmentId);
}