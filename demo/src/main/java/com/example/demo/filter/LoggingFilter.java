package com.example.demo.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class LoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();
        System.out.println(" URL is" + req.getRequestURI());



        try {
            // Pass the request along the filter chain
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            System.out.println(" Total req duration" + duration);
//            log.info("Outgoing Response : method={}, uri={}, status={}, duration={}ms",
//                    req.getMethod(), req.getRequestURI(), res.getStatus(), duration);
        }
    }
}
