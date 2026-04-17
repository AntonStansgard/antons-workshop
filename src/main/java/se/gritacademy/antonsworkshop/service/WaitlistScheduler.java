package se.gritacademy.antonsworkshop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import se.gritacademy.antonsworkshop.service.WaitlistService;

@Service
@RequiredArgsConstructor
public class WaitlistScheduler {

    private final WaitlistService waitlistService;

    @Scheduled(fixedDelay = 120000) // varannan minut
    public void promoteWaitlistBookings() {
        waitlistService.processWaitlist();
    }
}