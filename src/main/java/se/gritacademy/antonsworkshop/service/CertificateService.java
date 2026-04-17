package se.gritacademy.antonsworkshop.service;

import se.gritacademy.antonsworkshop.model.Certificate;

import java.util.List;
import java.util.Optional;

public interface CertificateService {
    Certificate createCertificate(Certificate certificate);

    Optional<Certificate> findById(Long id);

    List<Certificate> findAll();

    boolean userHasCertificate(Long userId, Long certificateId);
}
