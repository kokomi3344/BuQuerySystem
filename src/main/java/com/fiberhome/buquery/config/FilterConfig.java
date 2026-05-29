package com.fiberhome.buquery.config;

import com.fiberhome.buquery.filter.DecryptFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Value("${buquery.encrypt.enabled:true}")
    private boolean encryptEnabled;

    @Bean
    public FilterRegistrationBean<DecryptFilter> decryptFilterRegistration() {
        FilterRegistrationBean<DecryptFilter> registration = new FilterRegistrationBean<>();
        DecryptFilter decryptFilter = new DecryptFilter();
        decryptFilter.setEncryptEnabled(encryptEnabled);
        registration.setFilter(decryptFilter);
        registration.addUrlPatterns("/api/*");
        registration.setOrder(1);
        return registration;
    }
}
