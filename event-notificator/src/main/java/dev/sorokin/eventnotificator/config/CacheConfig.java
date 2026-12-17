package dev.sorokin.eventnotificator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

@Configuration
public class CacheConfig {

    @Bean
    public RedisScript<Long> incrUnreadScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/incr_unread.lua"));
        script.setResultType(Long.class);
        return script;
    }
}
