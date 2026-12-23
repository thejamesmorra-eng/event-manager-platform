package dev.sorokin.eventnotificator.listener;

import dev.sorokin.eventnotificator.config.RedisKeys;
import dev.sorokin.eventnotificator.model.NotificationsMarkedAsReadEvent;
import dev.sorokin.eventnotificator.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class UnreadCounterResetListener {

    private final NotificationRepository notificationRepository;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${notifications.unread-counter.ttl}")
    private Duration ttl;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleNotificationsMarkAsRead(NotificationsMarkedAsReadEvent event) {
        Long userId = event.userId();
        try {
            int updatedUserUnreadNotifCounter = notificationRepository.countByUserIdAndIsReadIsFalse(userId);
            stringRedisTemplate.opsForValue().set(
                    RedisKeys.unreadCounter(userId),
                    String.valueOf(updatedUserUnreadNotifCounter),
                    ttl);
        } catch (RedisConnectionFailureException | QueryTimeoutException e) {
            log.warn("Redis unavailable, update unread counter failed after mark-as-read", e);
        } catch (RuntimeException e) {
            log.warn("Failed to update unread counter for user:{}", userId, e);
        }
    }
}
