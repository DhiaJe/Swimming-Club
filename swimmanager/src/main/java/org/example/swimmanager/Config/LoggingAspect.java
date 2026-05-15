package org.example.swimmanager.Config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;


@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Pointcut: all methods in Controllers and Services packages.
     */
    @Pointcut("within(org.example.swimmanager.Controllers..*) || " +
              "within(org.example.swimmanager.Services..*)")
    public void applicationLayer() {}

    /**
     * Log method entry with arguments.
     */
    @Before("applicationLayer()")
    public void logBefore(JoinPoint joinPoint) {
        log.debug("▶ Entering : {}.{}() with args = {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }

    /**
     * Log method exit with return value.
     */
    @AfterReturning(pointcut = "applicationLayer()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.debug("◀ Returning : {}.{}() with result = {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                result);
    }

    /**
     * Log exceptions thrown.
     */
    @AfterThrowing(pointcut = "applicationLayer()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error("✖ Exception in {}.{}() → {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                ex.getMessage());
    }
}
