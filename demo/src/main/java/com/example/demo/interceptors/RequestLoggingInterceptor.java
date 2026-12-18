package com.example.demo.interceptors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingInterceptor.class);

    // 1. Runs before the controller method is invoked
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        long startTime = System.currentTimeMillis();
        request.setAttribute("startTime", startTime);
        
        logger.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        
        // Return true to continue the request, false to block it
        return true; 
    }

    // 2. Runs after the controller method finishes, before the view is rendered
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        logger.info("Controller executed for: {}", request.getRequestURI());
    }

    // 3. Runs after the complete request has finished (ideal for cleanup or metrics)
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        long startTime = (Long) request.getAttribute("startTime");
        long duration = System.currentTimeMillis() - startTime;
        
        logger.info("Request Completed: {} {} | Status: {} | Time Taken: {} ms",
                request.getMethod(), request.getRequestURI(), response.getStatus(), duration);
        
        if (ex != null) {
            logger.error("Request resulted in exception: ", ex);
        }
    }
}
