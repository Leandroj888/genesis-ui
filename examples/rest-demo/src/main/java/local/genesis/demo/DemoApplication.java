package local.genesis.demo;

import jakarta.validation.Validator;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.*;
import local.genesis.boot.*;
import local.genesis.core.metadata.*;
import local.genesis.validation.JakartaValidationContributor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class DemoApplication {
  public static void main(String[] args) {
    SpringApplication.run(DemoApplication.class, args);
  }

  public enum Status {
    ACTIVE,
    INACTIVE
  }

  public record Customer(
      BigDecimal creditLimit, @NotEmpty String name, String password, Status status) {}

  @Bean
  ResourceRegistration customerRegistration() {
    return registry -> registry.register("customer", Customer.class, Set.of("password"));
  }

  @Bean
  MetadataContributor validationContributor(Validator validator) {
    return new JakartaValidationContributor(validator);
  }

  @Bean
  MetadataContributor currencyContributor() {
    return (owner, name, type) ->
        name.equals("creditLimit")
            ? Optional.of(
                new PropertyMetadata(name, ValueType.DECIMAL, "currency", true, List.of()))
            : Optional.empty();
  }

  @Bean
  MetadataAccessPolicy resourceAccess() {
    return (authentication, resource) ->
        authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_METADATA"));
  }

  @Bean
  UserDetailsService demoUsers(Environment environment) {
    var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    var password = environment.getRequiredProperty("GENESIS_DEMO_PASSWORD");
    return new InMemoryUserDetailsManager(
        User.withUsername("demo").password(encoder.encode(password)).roles("METADATA").build());
  }

  @Bean
  SecurityFilterChain security(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(requests -> requests.anyRequest().authenticated())
        .httpBasic(Customizer.withDefaults())
        .build();
  }
}
