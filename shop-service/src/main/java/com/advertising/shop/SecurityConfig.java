package com.advertising.shop;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder encoder(){return new BCryptPasswordEncoder();}

    @Bean
    UserDetailsService users(JdbcTemplate jdbc){
        return name -> jdbc.query("SELECT username,password_hash,role FROM shop_users WHERE username=?",
                (rs,n)->User.withUsername(rs.getString("username")).password(rs.getString("password_hash"))
                        .roles(rs.getString("role")).build(),name)
                .stream().findFirst().orElseThrow(()->new UsernameNotFoundException("Unknown user"));
    }
    @Bean
    ApplicationRunner merchantAccount(JdbcTemplate jdbc,PasswordEncoder encoder,Environment env){
        return args -> {
            String password=env.getProperty("ECOSYSTEM_SHOP_PASSWORD","");
            if(!password.isBlank()){
                jdbc.update("""
                    INSERT INTO shop_users(username,password_hash,role) VALUES ('shop-demo',?,'MERCHANT')
                    ON CONFLICT(username) DO UPDATE SET password_hash=EXCLUDED.password_hash
                    """,encoder.encode(password));
            }else System.out.println("Set ECOSYSTEM_SHOP_PASSWORD to enable shop-demo");
        };
    }
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET,"/","/index.html","/product.html","/api/products",
                        "/api/products/*","/api/csrf","/favicon.ico","/login","/error").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/products/*/view").permitAll()
                .requestMatchers("/merchant.html","/api/merchant/**").hasAnyRole("MERCHANT","ADMIN")
                .anyRequest().authenticated())
                .formLogin(f->f.defaultSuccessUrl("/merchant.html",true))
                .logout(l->l.logoutSuccessUrl("/")).build();
    }
}
