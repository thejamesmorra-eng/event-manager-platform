package dev.sorokin.eventmanager.listener;

import dev.sorokin.eventmanager.config.CacheNames;
import dev.sorokin.eventmanager.model.EventStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class CacheEvictionListener {

    private final CacheManager cacheManager;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEventStatusChanged(EventStatusChangedEvent event) {
        try {
            Cache cache = cacheManager.getCache(CacheNames.EVENTS);
            if (cache != null) {
                cache.evictIfPresent("id:" + event.eventId());
            }
        } catch (Exception e) {
            log.warn("Failed to evict cache for event {}", event.eventId(), e);
        }
    }
}
