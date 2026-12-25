package com.advertising.ad.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class PlatformSecurity {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService users(JdbcTemplate jdbc) {
        return username -> jdbc.query("""
                SELECT username, password_hash, role, enabled
                FROM platform_members WHERE username=?
                """, (rs, n) -> User.withUsername(rs.getString("username"))
                .password(rs.getString("password_hash"))
                .roles(rs.getString("role")).disabled(!rs.getBoolean("enabled")).build(),
                username).stream().findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("Unknown member"));
    }

    @Bean
    ApplicationRunner seedMembers(JdbcTemplate jdbc, PasswordEncoder encoder, Environment env) {
        return args -> {
            seed(jdbc, encoder, env, "admin-demo", "平台管理员", "ADMIN", "ad-platform", "ECOSYSTEM_ADMIN_PASSWORD");
            seed(jdbc, encoder, env, "shop-demo", "优选商城", "MERCHANT", "shop-service", "ECOSYSTEM_SHOP_PASSWORD");
            seed(jdbc, encoder, env, "news-demo", "知新资讯", "MEDIA", "news-site", "ECOSYSTEM_NEWS_PASSWORD");
            seed(jdbc, encoder, env, "video-demo", "视频站", "MEDIA", "video-site", "ECOSYSTEM_VIDEO_PASSWORD");
        };
    }

    private void seed(JdbcTemplate jdbc, PasswordEncoder encoder, Environment env, String username,
                      String name, String role, String site, String variable) {
        String password = env.getProperty(variable, "");
        if (password.isBlank()) {
            System.out.println("Demo account configuration: set " + variable + " to enable " + username);
            return;
        }
        jdbc.update("""
                INSERT INTO platform_members(username,password_hash,display_name,role,site)
                VALUES (?,?,?,?,?) ON CONFLICT (username) DO UPDATE SET password_hash=EXCLUDED.password_hash
                """, username, encoder.encode(password), name, role, site);
    }

    // 站点间 API 使用 HTTP Basic，不接受浏览器会话作为认证。
    @Bean @Order(1)
    SecurityFilterChain integration(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/integration/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/integration/views", "/api/integration/campaigns").hasRole("MERCHANT")
                        .requestMatchers("/api/integration/recommend", "/api/integration/events").hasRole("MEDIA")
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults()).build();
    }

    @Bean
    SecurityFilterChain web(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a
                        .requestMatchers("/login", "/error", "/favicon.ico").permitAll()
                        .requestMatchers("/index.html", "/api/ads/**").hasRole("ADMIN")
                        .requestMatchers("/api/manage/members/**", "/api/manage/interests/**",
                                "/api/manage/review/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/manage/campaigns").hasRole("MERCHANT")
                        .anyRequest().authenticated())
                .formLogin(f -> f.defaultSuccessUrl("/manage.html", true))
                .logout(l -> l.logoutSuccessUrl("/manage.html")).build();
    }
}

