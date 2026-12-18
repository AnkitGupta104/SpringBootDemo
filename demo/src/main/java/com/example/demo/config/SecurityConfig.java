package com.example.demo.config;


import com.example.demo.filter.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {


//Added user details for authorization
//    @Bean
//    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder)
//    {
//
//        UserDetails admin = User.withUsername("Ankit").
//                password(passwordEncoder.encode("Ankit")).roles("ADMIN").build();
//
//        UserDetails user = User.withUsername("Anjali").
//                password(passwordEncoder.encode("Anjali")).roles("USER").build();
//
//        return new InMemoryUserDetailsManager(admin,user);
//    }
//
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
//        httpSecurity
//                .csrf().disable() // Disable CSRF for simplicity; be cautious in production
//                .authorizeHttpRequests()
//                // Permit all access to the unsecure endpoint
//                .requestMatchers("/api/emp/welcome").permitAll()
//                // Permit access to H2 console
//                .requestMatchers("/h2-console/**").permitAll()
//                // Require authentication for all other endpoints under /api/emp/**
//                .requestMatchers("/api/emp/**").authenticated()
//                .anyRequest().authenticated()
//                .and()
//                // Allow frames for H2 console
//                .headers().frameOptions().disable()
//                .and()
//                // Enable form-based login
//                .formLogin()
//                .and()
//                // Enable basic authentication
//                .httpBasic();
//
//        return httpSecurity.build();
//    }
//
//

    @Autowired
    private JwtAuthFilter authFilter;

    @Bean
    //authentication
    public UserDetailsService userDetailsService() {
//        UserDetails admin = User.withUsername("Basant")
//                .password(encoder.encode("Pwd1"))
//                .roles("ADMIN")
//                .build();
//        UserDetails user = User.withUsername("John")
//                .password(encoder.encode("Pwd2"))
//                .roles("USER","ADMIN","HR")
//                .build();
//        return new InMemoryUserDetailsManager(admin, user);
        return new UserInfoUserDetailsService();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.cors().and().
                csrf().disable()
                .authorizeHttpRequests()
                .requestMatchers("/auth/new","/auth/authenticate","api/emp/welcome","/h2-console/**","/dashboard.html")
                .permitAll()
                .and()
                .authorizeHttpRequests().requestMatchers("/new/api/**","/api/emp/**","/auth/debug/filters")
                .authenticated().and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
                .headers().frameOptions().disable()
                .and()
                .build();
    }


    /*
    @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/auth/new",
                            "/auth/authenticate",
                            "/api/emp/welcome",
                            "/h2-console/**",
                            "/dashboard.html"
                    ).permitAll()
                    .requestMatchers("/new/api/**", "/api/emp/**").authenticated()
                    .anyRequest().authenticated() // Fallback for any unlisted endpoints
            )
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers
                    .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin) // Safer than disable() for H2 Console
            )
            .build();
}


     */

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider authenticationProvider=new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService());
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
