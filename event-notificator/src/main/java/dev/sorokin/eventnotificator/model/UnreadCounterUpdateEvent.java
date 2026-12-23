package dev.sorokin.eventnotificator.model;

import java.util.Map;

public record UnreadCounterUpdateEvent(Map<Long, Long> notifPerUser) {
}
