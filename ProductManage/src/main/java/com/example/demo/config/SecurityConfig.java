package com.example.demo.config;

import com.example.demo.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider=new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception {

        http.csrf(csrf->csrf.disable());

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/register","/doRegister","/css/**","/js/**","/images/**").permitAll()
                // 👇 这些是"写操作"，只允许管理员
                .requestMatchers("/products/add",
                        "/products/save",
                        "/products/edit/**",
                        "/products/delete/**",
                        "/products/delete/batch").hasRole("ADMIN")
                // 👇 查询列表和详情，任何登录用户都可以
                .requestMatchers("/products/list", "/products/detail/**").authenticated()
                .anyRequest().permitAll()
        );


        http.formLogin(login->login
                .loginPage("/login")
                .loginProcessingUrl("/doLogin")
                .defaultSuccessUrl("/products/list",true)
                .failureUrl("/login?error=true")
                .permitAll()
        );

        http.rememberMe(r->r
                .key("demo-remember-me")
                .tokenValiditySeconds(86400)
        );

        http.logout(out->out
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .deleteCookies("JSESSIONID")
        );

        http.authenticationProvider(authenticationProvider());  // ← 你已有
        http.userDetailsService(userDetailsService);            // ← ⭐ 必须加上 ⭐


        return http.build();
    }
}
