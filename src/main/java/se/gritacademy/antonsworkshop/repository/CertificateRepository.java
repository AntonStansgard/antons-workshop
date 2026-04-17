package se.gritacademy.antonsworkshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.gritacademy.antonsworkshop.model.Certificate;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
}