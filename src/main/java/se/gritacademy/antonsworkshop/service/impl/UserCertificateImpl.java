package se.gritacademy.antonsworkshop.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.gritacademy.antonsworkshop.model.Certificate;
import se.gritacademy.antonsworkshop.model.User;
import se.gritacademy.antonsworkshop.model.UserCertificate;
import se.gritacademy.antonsworkshop.repository.CertificateRepository;
import se.gritacademy.antonsworkshop.repository.UserCertificateRepository;
import se.gritacademy.antonsworkshop.repository.UserRepository;
import se.gritacademy.antonsworkshop.service.UserCertificateService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserCertificateImpl implements UserCertificateService {

    private final UserCertificateRepository userCertificateRepository;
    private final UserRepository userRepository;
    private final CertificateRepository certificateRepository;


    @Override
    public UserCertificate assignCertificateToUser(Long userId, Long certificateId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));

        UserCertificate userCertificate = new UserCertificate();
        userCertificate.setUser(user);
        userCertificate.setCertificate(certificate);
        userCertificate.setCompletedAt(LocalDateTime.now());
        return userCertificateRepository.save(userCertificate);
    }


    @Override
    public List<UserCertificate> getCertificatesForUser(long userId) {
        return userRepository.findById(userId)
                .map(User::getCertificates)
                .orElseThrow(() ->new RuntimeException("User not found"));
    }

    @Override
    public void removeCertificateFromUser(Long userCertificateId) {
        userCertificateRepository.deleteById(userCertificateId);

    }
}
