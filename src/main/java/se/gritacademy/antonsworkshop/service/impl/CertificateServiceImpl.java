package se.gritacademy.antonsworkshop.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.gritacademy.antonsworkshop.model.Certificate;
import se.gritacademy.antonsworkshop.repository.CertificateRepository;
import se.gritacademy.antonsworkshop.repository.UserCertificateRepository;
import se.gritacademy.antonsworkshop.repository.UserRepository;
import se.gritacademy.antonsworkshop.service.CertificateService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserCertificateRepository userCertificateRepository;

    @Override
    public Certificate createCertificate(Certificate certificate) {
        return certificateRepository.save(certificate);
    }

    @Override
    public Optional<Certificate> findById(Long id) {
        return certificateRepository.findById(id);
    }

    @Override
    public List<Certificate> findAll() {
        return certificateRepository.findAll();
    }

    @Override
    public boolean userHasCertificate(Long userId, Long certificateId) {
        return userCertificateRepository.existsByUserIdAndCertificateId(userId, certificateId);
    }
}
