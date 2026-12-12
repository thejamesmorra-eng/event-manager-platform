package dev.sorokin.eventmanager.scheduler;

import dev.sorokin.eventcommon.kafka.dto.ChangeItemDto;
import dev.sorokin.eventcommon.kafka.dto.EventChangeKafkaMessageDto;
import dev.sorokin.eventcommon.kafka.enums.EventType;
import dev.sorokin.eventmanager.entity.EventEntity;
import dev.sorokin.eventmanager.model.EventStatus;
import dev.sorokin.eventmanager.model.EventStatusChangedEvent;
import dev.sorokin.eventmanager.repository.EventRepository;
import dev.sorokin.eventmanager.repository.RegistrationRepository;
import dev.sorokin.eventmanager.service.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EventStatusScheduler {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final OutboxService outboxService;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    @Scheduled(cron = "${scheduler.event-status.cron}")
    public void updateWaitStartStatuses() {
        List<EventEntity> eventEntities = eventRepository.findAllByStatusAndStartAtLessThanEqual(
                EventStatus.WAIT_START,
                LocalDateTime.now());

        for (EventEntity entity : eventEntities) {
            entity.setStatus(EventStatus.STARTED);
            applicationEventPublisher.publishEvent(new EventStatusChangedEvent(entity.getId()));
            EventChangeKafkaMessageDto message = createStatusChangeMessage(entity, EventStatus.WAIT_START, EventStatus.STARTED);
            outboxService.saveToOutbox(message);
        }
    }

    @Transactional
    @Scheduled(cron = "${scheduler.event-status.cron}")
    public void updateStartedStatuses() {
        List<EventEntity> eventEntities = eventRepository.findStartedToFinish(LocalDateTime.now());

        for (EventEntity entity : eventEntities) {
            entity.setStatus(EventStatus.FINISHED);
            applicationEventPublisher.publishEvent(new EventStatusChangedEvent(entity.getId()));
            EventChangeKafkaMessageDto message = createStatusChangeMessage(entity, EventStatus.STARTED, EventStatus.FINISHED);
            outboxService.saveToOutbox(message);
        }
    }

    private EventChangeKafkaMessageDto createStatusChangeMessage(
            EventEntity entity,
            EventStatus oldStatus,
            EventStatus newStatus) {
        return new EventChangeKafkaMessageDto(
                EventType.EVENT_UPDATED,
                entity.getId(),
                entity.getName(),
                entity.getOwner().getId(),
                null,
                registrationRepository.findAllUsersIdByEventId(entity.getId()),
                List.of(new ChangeItemDto("status", oldStatus.name(), newStatus.name()))
        );
    }
}
