package hr.abysalto.hiring.api.junior.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public WebSecurityCustomizer webSecurityCustomizer() {
		return (web) -> web.ignoring().requestMatchers("/swagger-ui/**", "/v3/api-docs*/**");
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(new Customizer<CsrfConfigurer<HttpSecurity>>() {
				@Override
				public void customize(CsrfConfigurer<HttpSecurity> httpSecurityCsrfConfigurer) {
					httpSecurityCsrfConfigurer.disable();
				}
			}).authorizeHttpRequests(authorizeRequests ->
			   authorizeRequests.requestMatchers("/swagger-ui/**").permitAll()
								.requestMatchers("/v3/api-docs*/**").permitAll()
								.requestMatchers("/css/**", "/js/**", "/webjars/**").permitAll()
								.anyRequest().authenticated())
			.httpBasic(Customizer.withDefaults())
			.formLogin(form -> form.loginPage("/login")
					.defaultSuccessUrl("/orders")
					.permitAll());
		return http.build();
	}

	@Bean
	public UserDetailsService userDetailsService() {
		UserDetails userDetails = User.withDefaultPasswordEncoder().username("user").password("password").roles("USER").build();
		return new InMemoryUserDetailsManager(userDetails);
	}

}
