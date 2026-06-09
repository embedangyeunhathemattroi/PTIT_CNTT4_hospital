package com.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    // Log thời gian thực thi + Request/Response cho Controller & Service
    @Around("execution(* com.controller.*.*(..)) || execution(* com.service.*.*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();

        logger.info("🚀 BẮT ĐẦU: {}", methodName);

        Object result;
        try {
            result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("✅ HOÀN THÀNH: {} - Thời gian: {} ms", methodName, executionTime);
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("❌ LỖI: {} - Thời gian: {} ms - Lỗi: {}", methodName, executionTime, e.getMessage());
            throw e;
        }
    }

    // Log chi tiết exception
    @Around("@annotation(org.springframework.transaction.annotation.Transactional)")
    public Object logTransaction(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        logger.info("🔄 TRANSACTION START: {}", methodName);
        try {
            Object result = joinPoint.proceed();
            logger.info("🔄 TRANSACTION COMMIT: {}", methodName);
            return result;
        } catch (Exception e) {
            logger.error("🔄 TRANSACTION ROLLBACK: {} - {}", methodName, e.getMessage());
            throw e;
        }
    }
}