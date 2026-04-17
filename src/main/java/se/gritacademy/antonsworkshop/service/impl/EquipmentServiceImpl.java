package se.gritacademy.antonsworkshop.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import se.gritacademy.antonsworkshop.model.Certificate;
import se.gritacademy.antonsworkshop.model.Equipment;
import se.gritacademy.antonsworkshop.repository.CertificateRepository;
import se.gritacademy.antonsworkshop.repository.EquipmentRepository;
import se.gritacademy.antonsworkshop.service.EquipmentService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentServiceImpl implements EquipmentService {

    @Autowired
    private CertificateRepository certificateRepository;
    private final EquipmentRepository equipmentRepository;

    @Override
    public Equipment createEquipment(Equipment equipment) {

        // Hämta certificate om ID finns
        if (equipment.getRequiredCertificate() != null
                && equipment.getRequiredCertificate().getId() != null) {

            Certificate cert = certificateRepository.findById(
                    equipment.getRequiredCertificate().getId()
            ).orElse(null);

            equipment.setRequiredCertificate(cert);
        }

        equipment.setCreatedAt(LocalDateTime.now());
        equipment.setAvailable(true); // Ny utrustning börjar som tillgänglig

        return equipmentRepository.save(equipment);
    }

    @Override
    public Equipment updateEquipment(Long id, Equipment updatedEquipment) {

        Equipment existing = equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        existing.setName(updatedEquipment.getName());
        existing.setDescription(updatedEquipment.getDescription());
        existing.setType(updatedEquipment.getType());

        //  Admin ändrar availability manuellt
        existing.setAvailable(updatedEquipment.isAvailable());

        // Hantera Certificate
        if (updatedEquipment.getRequiredCertificate() != null &&
                updatedEquipment.getRequiredCertificate().getId() != null) {

            Long certId = updatedEquipment.getRequiredCertificate().getId();

            existing.setRequiredCertificate(
                    certificateRepository.findById(certId)
                            .orElseThrow(() -> new RuntimeException("Certificate not found"))
            );

        } else {

            existing.setRequiredCertificate(null);
        }

        return equipmentRepository.save(existing);
    }

    @Override
    public Equipment getEquipmentById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
    }

    @Override
    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    @Override
    public void deleteEquipment(Long id) {
        equipmentRepository.deleteById(id);
    }

    @Override
    public void setAvailability(Long id, boolean available) {
        Equipment equipment = getEquipmentById(id);
        equipment.setAvailable(available);
        equipmentRepository.save(equipment);
    }

    @Override
    public List<Equipment> findByType(String type) {
        return equipmentRepository.findByTypeIgnoreCase(type);
    }

    @Override
    public List<String> getAllTypes() {
        return equipmentRepository.findAllTypes();
    }

    @Override
    public List<Equipment> getByType(String type) {
        return equipmentRepository.findByType(type);
    }
}