package dev.sorokin.eventnotificator.listener;

import dev.sorokin.eventnotificator.config.RedisKeys;
import dev.sorokin.eventnotificator.model.UnreadCounterUpdateEvent;
import dev.sorokin.eventnotificator.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class UnreadCounterUpdateListener {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisScript<Long> incrUnreadScript;
    private final NotificationRepository notificationRepository;

    @Value("${notifications.unread-counter.ttl}")
    private Duration ttl;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUnreadCounterChanged(UnreadCounterUpdateEvent event) {

        for (Map.Entry<Long, Long> entry : event.notifPerUser().entrySet()) {
            Long userId = entry.getKey();
            Long createdCount = entry.getValue();

            try {
                Long result = stringRedisTemplate.execute(
                        incrUnreadScript,
                        List.of(RedisKeys.unreadCounter(userId)),
                        String.valueOf(createdCount));

                if (Long.valueOf(-1).equals(result)) {
                    int unreadCount = notificationRepository.countByUserIdAndIsReadIsFalse(userId);
                    stringRedisTemplate.opsForValue().setIfAbsent(
                            RedisKeys.unreadCounter(userId),
                            String.valueOf(unreadCount),
                            ttl);
                }
            } catch (RedisConnectionFailureException | QueryTimeoutException e) {
                log.warn("Redis unavailable, unread counter skipped", e.getCause());
                break;
            } catch (RuntimeException e) {
                log.warn("Failed to update unread counter for user:{}", userId, e);
            }
        }
    }
}
