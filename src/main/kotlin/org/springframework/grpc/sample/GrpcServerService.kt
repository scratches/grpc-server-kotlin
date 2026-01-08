package org.springframework.grpc.sample

import io.grpc.Context
import org.springframework.grpc.sample.proto.HelloReply
import org.springframework.grpc.sample.proto.HelloRequest
import org.springframework.grpc.sample.proto.SimpleGrpcKt
import org.springframework.grpc.server.security.SecurityContextServerInterceptor
import org.springframework.stereotype.Service
import org.springframework.security.core.context.SecurityContextHolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

@Service
class GrpcServerService : SimpleGrpcKt.SimpleCoroutineImplBase() {

    override suspend fun sayHello(request: HelloRequest): HelloReply {

        SecurityContextHolder.getContext().getAuthentication()?.let {
            println("Authenticated user: ${it.name} with authorities: ${it.authorities}")
        } ?: println("No authenticated user")

        if (request.name.startsWith("error")) {
            throw IllegalArgumentException("Bad name: ${request.name}")
        }

        if (request.name.startsWith("internal")) {
            RuntimeException().printStackTrace()
            throw RuntimeException()
        }

        return HelloReply.newBuilder()
            .setMessage("Hello ==> ${request.name}")
            .build()
    }

    override fun streamHello(request: HelloRequest): Flow<HelloReply> {
        return (1..10)
            .map { HelloReply.newBuilder().setMessage("Hello ($it)  ==> ${request.name}").build() }
            .asFlow()
    }
}
