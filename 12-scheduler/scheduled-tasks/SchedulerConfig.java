package com.example.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 스케줄러 설정 및 예제
 */
@Slf4j
@Component
@EnableScheduling
public class SchedulerConfig {

    /**
     * 고정 간격 실행 (5초마다)
     */
    @Scheduled(fixedRate = 5000)
    public void fixedRateTask() {
        log.info("Fixed rate task executed");
    }

    /**
     * 고정 지연 실행 (이전 작업 완료 후 5초 뒤)
     */
    @Scheduled(fixedDelay = 5000)
    public void fixedDelayTask() {
        log.info("Fixed delay task executed");
    }

    /**
     * Cron 표현식 (매일 오전 9시)
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void cronTask() {
        log.info("Cron task executed at 9 AM");
    }

    /**
     * 매일 자정 실행
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void dailyTask() {
        log.info("Daily task executed at midnight");
    }

    /**
     * 매주 월요일 오전 10시
     */
    @Scheduled(cron = "0 0 10 * * MON")
    public void weeklyTask() {
        log.info("Weekly task executed on Monday at 10 AM");
    }
}

/* Cron 표현식
초 분 시 일 월 요일
0 0 9 * * * : 매일 9시
0 0 12 * * MON-FRI : 평일 12시
0 0/30 * * * * : 30분마다
*/
