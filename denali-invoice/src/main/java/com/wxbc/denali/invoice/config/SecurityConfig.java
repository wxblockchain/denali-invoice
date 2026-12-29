package com.wxbc.denali.invoice.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;

/**
 * @author xiangchaolei
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(securedEnabled = true, proxyTargetClass = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final DataSource dataSource;
    private final String adminUsername;
    private final String adminPassword;
    private final String rememberMeKey;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    public SecurityConfig(DataSource dataSource,
                          @Value("${security.admin.username}") String adminUsername,
                          @Value("${security.admin.password}") String adminPassword,
                          @Value("${security.remember-me.key}") String rememberMeKey) {
        this.dataSource = dataSource;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.rememberMeKey = rememberMeKey;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        if (!StringUtils.hasText(adminPassword)) {
            throw new IllegalStateException("security.admin.password (ADMIN_PASSWORD) must not be empty");
        }
        auth.inMemoryAuthentication().passwordEncoder(passwordEncoder)
                .withUser(adminUsername).password(passwordEncoder.encode(adminPassword)).roles("ADMIN");
    }

    @Override
    public void configure(WebSecurity web) {
        web.ignoring().antMatchers("/static/**",
                "/js/**",
                "/css/**",
                "/img/**",
                "/plugins/**",
                "/scss/**",
                "/common/**");
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        if (!StringUtils.hasText(rememberMeKey)) {
            throw new IllegalStateException("security.remember-me.key (REMEMBER_ME_KEY) must not be empty");
        }
        http
                .csrf().disable()
                .headers()
                .frameOptions().sameOrigin()
                .and()
                .authorizeRequests()
                .antMatchers("/js/**", "/css/**", "/images/**", "/plugins/**", "/scss/**", "/common/**", "/*/hehe/**", "/maps/**", "/vendors/**", "/build/**", "/*.css",
                        "/invoice/**", "/invoice/ocr", "/async/ocr-result", "/async/ocr", "/swagger-ui.html", "/webjars/**", "/swagger-resources/**",
                        "/v2/api-docs/**", "/actuator/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/statistics/index")
                .failureUrl("/login?error")
                .permitAll()
                .and()
                .logout()
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout")
                .permitAll()
                .and()
                .rememberMe()
                .key(rememberMeKey)
                .tokenRepository(persistentTokenRepository())
                .tokenValiditySeconds(30 * 24 * 60 * 60)
                .and()
                .exceptionHandling()
        ;
    }

    PersistentTokenRepository persistentTokenRepository() {
        JdbcTokenRepositoryImpl tokenRepositoryImpl = new JdbcTokenRepositoryImpl();
        tokenRepositoryImpl.setDataSource(dataSource);
        return tokenRepositoryImpl;
    }
}
