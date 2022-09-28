package com.taxi.config

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories
import org.springframework.data.redis.serializer.RedisSerializationContext

@EnableRedisRepositories
@Configuration
class RedisConfig(@Autowired val redisProperties: RedisProperties) {
    @Bean
    fun connectionFactory(): LettuceConnectionFactory =
        LettuceConnectionFactory(redisProperties.database, redisProperties.port)

    @Bean
    fun taxiTemplate(connectionFactory: LettuceConnectionFactory): ReactiveRedisTemplate<String, String> =
        ReactiveRedisTemplate(connectionFactory, RedisSerializationContext.string());
}