package se.gritacademy.antonsworkshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import se.gritacademy.antonsworkshop.model.Equipment;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findByTypeIgnoreCase(String type);

    List<Equipment> findByTypeContainingIgnoreCase(String type);

    // Hämta alla unika typer
    @Query("SELECT DISTINCT e.type FROM Equipment e")
    List<String> findAllTypes();

    // Hämta utrustning baserat på typ
    List<Equipment> findByType(String type);
}
