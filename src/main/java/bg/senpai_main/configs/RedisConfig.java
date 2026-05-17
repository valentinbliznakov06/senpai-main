package bg.senpai_main.configs;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static bg.senpai_main.configs.RedisValue.*;

@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());


        BasicPolymorphicTypeValidator validator = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType("bg.senpai_main")
                .allowIfBaseType("java.util")
                .allowIfBaseType("org.springframework.data.domain")
                .build();

        objectMapper.activateDefaultTyping(
                validator,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );

        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);

        RedisSerializationContext.SerializationPair<Object> pair =
                RedisSerializationContext.SerializationPair.fromSerializer(serializer);

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration
                .defaultCacheConfig()
                .disableCachingNullValues()
                .serializeValuesWith(pair)
                .entryTtl(Duration.ofMinutes(5));

        Map<String, RedisCacheConfiguration> configs = new HashMap<>();

        configs.put(Values.COMMENTS_BY_EPISODE,
                defaultConfig.entryTtl(Duration.ofMinutes(2)));

        configs.put(Values.FAVORITES_BY_MEMBER,
                defaultConfig.entryTtl(Duration.ofMinutes(10)));

        configs.put(Values.WATCH_HISTORY_BY_MEMBER,
                defaultConfig.entryTtl(Duration.ofMinutes(10)));

        configs.put(Values.MEMBER_BY_ID,
                defaultConfig.entryTtl(Duration.ofMinutes(30)));


        return RedisCacheManager.builder(connectionFactory)
                .transactionAware()
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(configs)
                .build();
    }
}
