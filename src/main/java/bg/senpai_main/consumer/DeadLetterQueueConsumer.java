package bg.senpai_main.consumer;

import bg.senpai.common.entity.FailedKafkaEvent;
import bg.senpai_main.repositories.FailedKafkaEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeadLetterQueueConsumer {

    private final FailedKafkaEventRepository failedEventRepository;

    @KafkaListener(topics = "senpai-main.DLT", groupId = "senpai-main-dlt-group")
    public void consumeAllSystemErrors(
            ConsumerRecord<String, Object> record,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String dltTopic,
            @Header(name = "kafka_dlt-original-topic", required = false) String originalTopic,
            @Header(name = "kafka_dlt-exception-message", required = false) String exceptionMessage,
            @Header(name = "kafka_dlt-exception-stacktrace", required = false) String stacktrace) {

        log.error("Event from original topic [{}] failed", originalTopic);

        String payload = (record.value() != null) ? record.value().toString() : "Unparseable Poison Pill Bytes";

        FailedKafkaEvent failedEvent = FailedKafkaEvent.builder()
                .topic(originalTopic != null ? originalTopic : dltTopic)
                .failedAt(LocalDateTime.now())
                .exceptionMessage(exceptionMessage != null ? exceptionMessage : "Deserialization / Poison Pill Error")
                .exceptionStacktrace(stacktrace)
                .eventPayload(payload)
                .build();

        failedEventRepository.save(failedEvent);
    }
}
