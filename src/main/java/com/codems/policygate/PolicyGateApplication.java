package com.codems.policygate;

import com.codems.policygate.common.config.properties.CorsConfigProperties;
import com.codems.policygate.common.config.properties.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        CorsConfigProperties.class,
        JwtProperties.class,

})
public class PolicyGateApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolicyGateApplication.class, args);
    }

}
