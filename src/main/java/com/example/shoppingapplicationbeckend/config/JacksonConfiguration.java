package com.example.shoppingapplicationbeckend.config;

import com.example.shoppingapplicationbeckend.dto.Views;
import com.fasterxml.jackson.databind.MapperFeature;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

@Configuration
public class JacksonConfiguration implements WebMvcConfigurer {
    
    @Override
    public void configureMessageConverters(List<org.springframework.http.converter.HttpMessageConverter<?>> converters) {
        converters.add(mappingJackson2HttpMessageConverter());
    }
    
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter() {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter() {
            @Override
            protected void writeInternal(Object object, HttpOutputMessage outputMessage)
                    throws IOException, HttpMessageNotWritableException {
                
                ObjectMapper mapper = getObjectMapper();
                
                // Determine view based on user role
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                Class<?> view = Views.User.class; // Default to user view
                
                if (authentication != null && authentication.isAuthenticated()) {
                    Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
                    boolean isAdmin = authorities.stream()
                            .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
                    
                    if (isAdmin) {
                        view = Views.Admin.class;
                    }
                }
                
                // Create a new ObjectMapper with the view configuration
                ObjectMapper viewMapper = mapper.copy();
                viewMapper.setConfig(viewMapper.getSerializationConfig().withView(view));
                
                // Serialize using the configured view
                outputMessage.getBody().write(viewMapper.writeValueAsBytes(object));
            }
        };
        
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule()); // Enable Java 8 date/time support
        mapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // Write dates as ISO-8601 strings
        mapper.disable(MapperFeature.DEFAULT_VIEW_INCLUSION);
        converter.setObjectMapper(mapper);
        
        return converter;
    }
}
