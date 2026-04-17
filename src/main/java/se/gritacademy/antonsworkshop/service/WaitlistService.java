package se.gritacademy.antonsworkshop.service;

import se.gritacademy.antonsworkshop.model.Waitlist;

import java.time.LocalDateTime;
import java.util.List;

public interface WaitlistService {

    Waitlist addToWaitlist(Long userId, Long equipmentId,
                           LocalDateTime requestedStart, LocalDateTime requestedEnd);

    void removeFromWaitlist(Long waitlistId);

    List<Waitlist> getWaitlistForEquipment(Long equipmentId);

    void tryPromoteNextUser(Long equipmentId);

    void processWaitlist();
}
