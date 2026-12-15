package tn.esprit.tpfoyer.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("execution(* tn.esprit.tpfoyer.service.*.*(..))")
    public void serviceMethods() {}

    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("[BEFORE] Methode : {} | Parametres : {}",
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }

    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("[AFTER] Fin de la methode : {}",
                joinPoint.getSignature().getName());
    }

    @AfterReturning("serviceMethods()")
    public void logAfterReturning(JoinPoint joinPoint) {
        log.info("[AFTER RETURNING] Execution reussie : {}",
                joinPoint.getSignature().getName());
    }
}