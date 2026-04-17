package se.gritacademy.antonsworkshop.service;

import se.gritacademy.antonsworkshop.model.Equipment;

import java.util.List;

public interface EquipmentService {
    Equipment createEquipment(Equipment equipment);
    Equipment updateEquipment(Long id, Equipment updatedEquipment);
    Equipment getEquipmentById(Long id);
    List<Equipment> getAllEquipment();
    void deleteEquipment(Long id);
    void setAvailability(Long id, boolean available);
    List<Equipment> findByType(String type);
    List<String> getAllTypes();
    List<Equipment> getByType(String type);
}
