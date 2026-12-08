package com.example.redclassic.scheduler;

import com.example.redclassic.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 预约过期扫描任务。
 *
 * <p>每隔一小时把排队中/待取书中已经超过 expire_time 的记录置为“已过期”，
 * 避免读者不打开后台页面时，过期预约一直占着队列。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationScheduler {

    private final ReservationService reservationService;

    @Scheduled(
            initialDelayString = "${reservation.expire.initial-delay-ms:60000}",
            fixedDelayString = "${reservation.expire.scan-ms:3600000}"
    )
    public void expireReservations() {
        try {
            int count = reservationService.expireStale();
            if (count > 0) {
                log.info("预约过期扫描完成，共处理 {} 条过期预约", count);
            }
        } catch (Exception ex) {
            // 定时任务异常不能抛出，否则后续调度会被取消
            log.error("预约过期扫描失败", ex);
        }
    }
}
