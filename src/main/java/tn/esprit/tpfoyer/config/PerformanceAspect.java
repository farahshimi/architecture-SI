package tn.esprit.tpfoyer.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* tn.esprit.tpfoyer.service.*.*(..))")
    public Object measureExecutionTime(
            ProceedingJoinPoint joinPoint) throws Throwable {

        long start = System.currentTimeMillis();

        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;

            log.info("[AROUND] Methode : {} | Duree : {} ms",
                    joinPoint.getSignature().getName(), duration);

            if (duration > 1000) {
                log.warn("[PERFORMANCE] Methode lente : {}",
                        joinPoint.getSignature().getName());
            }
        }
    }
}