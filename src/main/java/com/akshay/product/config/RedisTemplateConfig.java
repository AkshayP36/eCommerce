package com.akshay.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
public class RedisTemplateConfig {

//    @Bean
//    JedisConnectionFactory jedisConnectionFactory(){
//        return new JedisConnectionFactory();
//    }

    //Generic Redis Template:
//    @Bean
//    public RedisTemplate<String, Object> redisTemplate(){
//        //Create a object of RedisTemplate and define datatype of k,v
//        RedisTemplate<String, Object> template = new RedisTemplate<>();
//        //Setting the connection factory
//        template.setConnectionFactory(jedisConnectionFactory());
//
//        // ✅ String keys
//        template.setKeySerializer(RedisSerializer.string());
//        template.setHashKeySerializer(RedisSerializer.string());
//
//        // ✅ JSON values (modern replacement)
//        template.setValueSerializer(RedisSerializer.json());
//        template.setHashValueSerializer(RedisSerializer.json());
//
//        template.afterPropertiesSet();
//
//        return template;
//
//    }


    //Better design: Type casting in Generics
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        template.setKeySerializer(RedisSerializer.string());
        template.setValueSerializer(RedisSerializer.json());

        return template;
    }

}
