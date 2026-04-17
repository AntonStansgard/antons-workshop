package se.gritacademy.antonsworkshop.service;


import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingScheduler {
    private final BookingService bookingService;

    @Scheduled(fixedDelay = 60000)
    public void checkExpiredBookings() {
        bookingService.expireOldBookings();
    }
}
