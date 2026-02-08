package kr.go.smes.sso.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // H2 Console 허용
                        .requestMatchers(PathRequest.toH2Console()).permitAll()
                        // 정적 리소스 허용 (css, js, images, favicon 등)
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        // OAuth 관련 엔드포인트 및 에러 페이지 허용
                        .requestMatchers("/oauth/**", "/mock/**", "/error").permitAll()
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
