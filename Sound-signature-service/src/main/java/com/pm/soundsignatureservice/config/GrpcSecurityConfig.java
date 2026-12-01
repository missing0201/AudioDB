package com.pm.soundsignatureservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.grpc.server.security.AuthenticationProcessInterceptor;
import org.springframework.grpc.server.security.GrpcSecurity;
import org.springframework.security.config.Customizer;

@Configuration
public class GrpcSecurityConfig {

    /**
     * Reading a signature is public (the catalogue is browsable without login), so
     * personal-audio-service may call GetSignature without forwarding a token.
     * Creating or changing a signature still needs a valid JWT; the admin permission
     * itself is checked in personal-audio-service before it calls these methods.
     */
    @Bean
    @GlobalServerInterceptor
    // Not named "grpcSecurity": Spring Boot's gRPC auto-configuration already uses that bean name.
    AuthenticationProcessInterceptor signatureAuthInterceptor(GrpcSecurity grpc) throws Exception {
        return grpc
                .authorizeRequests(requests -> requests
                        .methods("SoundSignatureService/GetSignature").permitAll()
                        .allRequests().authenticated())
                .oauth2ResourceServer(resourceServer -> resourceServer.jwt(Customizer.withDefaults()))
                .build();
    }
}
