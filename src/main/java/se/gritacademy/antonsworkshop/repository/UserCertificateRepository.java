package se.gritacademy.antonsworkshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.gritacademy.antonsworkshop.model.Certificate;
import se.gritacademy.antonsworkshop.model.User;
import se.gritacademy.antonsworkshop.model.UserCertificate;

import java.util.List;

public interface UserCertificateRepository extends JpaRepository<UserCertificate, Long> {

    List<UserCertificate> findByUser(User user);

    List<UserCertificate> findByCertificate(Certificate certificate);

    boolean existsByUserAndCertificate(User user, Certificate certificate);

    boolean existsByUserIdAndCertificateId(Long userId, Long certificateId);
}