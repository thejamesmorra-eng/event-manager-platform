package dev.sorokin.eventnotificator.model;

import java.util.List;

public record UnreadCounterUpdateEvent(List<Long> subscribers) {
}
