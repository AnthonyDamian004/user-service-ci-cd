package com.cat.user.service.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around("execution(* com.cat.user.service.controller..*(..)) || " +
            "execution(* com.cat.user.service.service..*(..))")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        String args = Arrays.stream(joinPoint.getArgs())
                .map(arg -> arg instanceof Loggable ? ((Loggable) arg).toMaskedString() : String.valueOf(arg))
                .collect(Collectors.joining(", "));

        log.debug("Entering: {} args=[{}]", method, args);
        long start = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            log.debug("Exiting: {} — {}ms — OK", method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            log.warn("Exiting: {} — {}ms — {}", method, System.currentTimeMillis() - start,
                    ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
