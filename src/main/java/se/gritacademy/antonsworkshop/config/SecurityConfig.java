package se.gritacademy.antonsworkshop.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import se.gritacademy.antonsworkshop.service.CustomUserDetailsService;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain filter(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth -> auth

                // publica routes
                .requestMatchers(
                        "/login",
                        "/users/register",
                        "/css/**",
                        "/js/**",
                        "/images/**"
                ).permitAll()

                // bara admin
                .requestMatchers("/users").hasRole("ADMIN")

                // Users may edit their own profile
                .requestMatchers("/users/*/edit").authenticated()
                .requestMatchers("/users/*").authenticated()

                // admin- equipment actions
                .requestMatchers(
                        "/equipment/create",
                        "/equipment/*/edit",
                        "/equipment/*/delete",
                        "/equipment/*/availability"
                ).hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/equipment/*/availability")
                .hasRole("ADMIN")

                .requestMatchers(
                        "/certificates/create",
                        "/certificates/assign/**"
                ).hasRole("ADMIN")


                .requestMatchers(HttpMethod.POST, "/waitlist/add").hasRole("USER")


                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/equipment", true)
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
        );

        http.authenticationProvider(authProvider());

        return http.build();
    }
}