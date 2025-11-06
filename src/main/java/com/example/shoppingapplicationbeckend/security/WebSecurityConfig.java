package com.example.shoppingapplicationbeckend.security;

import com.example.shoppingapplicationbeckend.security.jwt.AuthEntryPointJwt;
import com.example.shoppingapplicationbeckend.security.jwt.AuthTokenFilter;
import com.example.shoppingapplicationbeckend.security.services.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Override
    public void configure(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Using NoOpPasswordEncoder for plain text passwords (NOT RECOMMENDED FOR PRODUCTION)
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
            .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
            .authorizeRequests()
                // Public endpoints (no /api prefix to match Postman collection)
                .antMatchers("/signup").permitAll()
                .antMatchers("/login").permitAll()
                
                .antMatchers(HttpMethod.PATCH, "/products/*").hasRole("ADMIN")
                .antMatchers("/products/all").hasAnyRole("USER", "ADMIN")
                .antMatchers("/products/*").hasAnyRole("USER", "ADMIN") 
                .antMatchers("/products").hasRole("ADMIN") // POST - admin only
                .antMatchers("/products/frequent/**").hasRole("USER")
                .antMatchers("/products/recent/**").hasRole("USER")
                .antMatchers("/products/profit/**").hasRole("ADMIN")
                .antMatchers("/products/popular/**").hasRole("ADMIN")
                .antMatchers("/orders/**").hasAnyRole("USER", "ADMIN")
                // Watchlist endpoints - authenticated users only
                .antMatchers("/watchlist/**").hasAnyRole("USER", "ADMIN")
                // All other endpoints require authentication
                .anyRequest().authenticated();

        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
    }
}
