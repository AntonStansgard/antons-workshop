package se.gritacademy.antonsworkshop.service;

import se.gritacademy.antonsworkshop.model.Certificate;
import se.gritacademy.antonsworkshop.model.UserCertificate;

import java.util.List;

public interface UserCertificateService {

    UserCertificate assignCertificateToUser(Long userId, Long certificateId);


    List<UserCertificate> getCertificatesForUser(long userId);

    void removeCertificateFromUser(Long userCertificateId);
}
