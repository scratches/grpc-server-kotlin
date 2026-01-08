package org.springframework.grpc.sample


import io.grpc.Status
import io.grpc.Metadata
import io.grpc.ServerCall
import io.grpc.ServerInterceptor
import io.grpc.kotlin.CoroutineContextServerInterceptor
import kotlin.coroutines.CoroutineContext

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.grpc.server.GlobalServerInterceptor
import org.springframework.grpc.server.security.GrpcSecurity
import org.springframework.grpc.server.exception.GrpcExceptionHandler
import org.springframework.security.core.userdetails.User
import org.springframework.security.config.Customizer
import org.springframework.security.provisioning.InMemoryUserDetailsManager

@SpringBootApplication
open class GrpcServerApplication {

    @Bean
    open fun globalInterceptor(): GrpcExceptionHandler = GrpcExceptionHandler { exception -> 
        when (exception) {
            is IllegalArgumentException -> Status.INVALID_ARGUMENT.withDescription(exception.message).asException();
            else -> null
        }
    }

    @Bean
    open fun inMemoryUserDetailsService() : InMemoryUserDetailsManager = InMemoryUserDetailsManager(
        User.withUsername("user")
            .password("{noop}user")
            .authorities("ROLE_USER")
            .build(),
        User.withUsername("admin")
            .password("{noop}admin")
            .authorities("ROLE_ADMIN")
            .build()
    )

    @Bean
    @GlobalServerInterceptor
    open fun authenticationInterceptor(grpc : GrpcSecurity): ServerInterceptor = grpc.authorizeRequests( { requests -> 
            requests.methods("Simple/StreamHello")
                .hasAuthority("ROLE_ADMIN")
                .methods("Simple/SayHello")
                .hasAuthority("ROLE_USER")
                .methods("grpc.*/*")
                .permitAll()
                .allRequests()
                .denyAll() })
        .httpBasic(Customizer.withDefaults())
        .build()

}

fun main(args: Array<String>) {
    runApplication<GrpcServerApplication>(*args)
}
