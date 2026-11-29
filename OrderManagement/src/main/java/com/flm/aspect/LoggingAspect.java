package com.flm.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.flm.dto.ItemResponseDTO;

@Aspect
@Component
public class LoggingAspect {
	
	private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
	
	@Before("execution(* com.flm.controller.ItemController.getItemById(..))")
	public void logBefore(JoinPoint joinPoint) {
		logger.info("Entering into method : {}", joinPoint.getSignature().getName());
	}
	
	@After("execution(* com.flm.controller.ItemController.getItemById(..))")
	public void logAfter(JoinPoint joinPoint) {
		logger.info("Returning from method : {}", joinPoint.getSignature().getName());
	}
	
	@Before("execution(* com.flm.service.impl.*.*(..))")
	public void beforeService(JoinPoint joinPoint) {
		logger.info("Entering into Service Layer : {}", joinPoint.getSignature().getName());
	}
	
	@After("execution(* com.flm.service.impl.*.*(..))")
	public void afterService(JoinPoint joinPoint) {
		logger.info("Returning From Service Layer : {}", joinPoint.getSignature().getName());
	}
	
	@AfterThrowing(
			pointcut = "execution(* com.flm.service.impl.*.*(..))",
			throwing = "ex"
			)
	public void afterThrowing(Exception ex) {
		logger.error("Exception occured : {}", ex.getMessage());
	}
	
	@Around("execution(* com.flm.service.impl.ItemServiceImpl.getItemById(..))")
	public ItemResponseDTO aroundGetItemById(ProceedingJoinPoint pjp) throws Throwable {
		logger.info("Starting Item Service Impl Get Item By Id");
		
		Object result = pjp.proceed();
		
		logger.info("Retruning from Item Service Impl Get Item By Id");
		
		return (ItemResponseDTO) result;
	}

}
