package se.korgoran.screen.queue;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.WebSecurityConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfiguration;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class ScreenSecurityConfiguration {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((auth) -> auth.requestMatchers("/ws-swapper").permitAll())
                .authorizeHttpRequests((auth) -> auth.anyRequest().permitAll())
                .sessionManagement((sess) -> sess.disable())
                .requiresChannel((ht) -> ht.anyRequest().requiresInsecure())
                .httpBasic(withDefaults());

        http.csrf((csrf) -> csrf.disable());
        return http.build();
    }

}
