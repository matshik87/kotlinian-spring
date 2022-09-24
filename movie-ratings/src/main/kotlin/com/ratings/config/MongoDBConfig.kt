package com.ratings.config

import com.mongodb.reactivestreams.client.MongoClient
import com.mongodb.reactivestreams.client.MongoClients
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MongoDBConfig(@Value("\${mongodb.url}") val mongoDbUrl: String) {

    @Bean
    fun mongoClient(): MongoClient = MongoClients.create(mongoDbUrl)
}