package com.taxi.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.ObjectReader
import com.fasterxml.jackson.databind.ObjectWriter
import com.taxi.config.listener.TaxiBookingAcceptedEventMessageListener
import com.taxi.entity.TaxiBooking
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.data.redis.listener.ChannelTopic
import org.springframework.data.redis.listener.RedisMessageListenerContainer
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer


@EnableRedisRepositories
@Configuration
class RedisConfig(@Autowired val redisProperties: RedisProperties) {
    @Bean
    fun connectionFactory(): ReactiveRedisConnectionFactory =
        LettuceConnectionFactory(redisProperties.database, redisProperties.port)

    @Bean
    fun reactiveRedisTemplate(connectionFactory: ReactiveRedisConnectionFactory): ReactiveRedisTemplate<String, TaxiBooking> {
        val valueSerializer = Jackson2JsonRedisSerializer(TaxiBooking::class.java)
        val serializationContext = RedisSerializationContext
            .newSerializationContext<String, TaxiBooking>(StringRedisSerializer())
            .key(StringRedisSerializer())
            .value(valueSerializer)
            .hashKey(StringRedisSerializer())
            .hashValue(valueSerializer)
            .build()
        return ReactiveRedisTemplate(connectionFactory, serializationContext)
    }

    @Bean
    fun redisQueueTemplate(connectionFactory: ReactiveRedisConnectionFactory): ReactiveRedisTemplate<String, String> =
        ReactiveRedisTemplate(connectionFactory, RedisSerializationContext.string())

    @Bean
    fun topic(): ChannelTopic? {
        return ChannelTopic(redisProperties.acceptEventChannel)
    }

    @Bean
    fun objectMapper(): ObjectMapper = ObjectMapper()

    @Bean
    fun objectReader(objectMapper: ObjectMapper): ObjectReader = objectMapper.reader()

    @Bean
    fun objectWriter(objectMapper: ObjectMapper): ObjectWriter = objectMapper.writer()

    @Bean
    fun container(
        connectionFactory: RedisConnectionFactory,
        eventMessageListener: TaxiBookingAcceptedEventMessageListener,
        topic: ChannelTopic
    ): RedisMessageListenerContainer {
        val containerListener = RedisMessageListenerContainer()
        containerListener.setConnectionFactory(connectionFactory)
        containerListener.addMessageListener(eventMessageListener, topic)
        return containerListener
    }
}