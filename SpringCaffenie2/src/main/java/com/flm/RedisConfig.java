package com.flm;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
public class RedisConfig {
	
	@Bean
	public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
		
		StringRedisSerializer keySerializer = new StringRedisSerializer();
		
		BasicPolymorphicTypeValidator validator =
                BasicPolymorphicTypeValidator.builder()
                    .allowIfSubType("com.flm")
                    .build();
		
		 GenericJacksonJsonRedisSerializer valueSerializer =
	                GenericJacksonJsonRedisSerializer.builder()
	                    .enableDefaultTyping(validator)
	                    .build();
		 
		RedisCacheConfiguration configuration = RedisCacheConfiguration.defaultCacheConfig()
		.serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(keySerializer))
		.serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer))
		.entryTtl(Duration.ofMinutes(5))
		.disableCachingNullValues();
		
		return RedisCacheManager.builder(connectionFactory)
				.cacheDefaults(configuration)
				.build();
		
	}

}
