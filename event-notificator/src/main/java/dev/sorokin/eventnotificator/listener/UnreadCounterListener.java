package dev.sorokin.eventnotificator.listener;

import dev.sorokin.eventnotificator.config.CacheNames;
import dev.sorokin.eventnotificator.model.UnreadCounterUpdateEvent;
import dev.sorokin.eventnotificator.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UnreadCounterListener {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisScript<Long> incrUnreadScript;
    private final NotificationRepository notificationRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUnreadCounterChanged(UnreadCounterUpdateEvent event) {
        for (Long userId : event.subscribers()) {
            Long result = stringRedisTemplate.execute(
                    incrUnreadScript,
                    List.of(CacheNames.NOTIFICATIONS + userId),
                    String.valueOf(1)
            );

            if (result.equals(-1L)) {
                int userUnreadNotif = notificationRepository.countByUserIdAndIsReadIsFalse(userId);
                stringRedisTemplate.opsForValue().set(CacheNames.NOTIFICATIONS + userId, String.valueOf(userUnreadNotif));
            }
        }
    }
}
