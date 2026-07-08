package bg.senpai_main.consumer;

import bg.senpai_main.services.MemberService;
import com.valka.notification.avro.UserRegisteredEvent;
import com.valka.notification.avro.UserUploadPfPEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MemberConsumer {
    private final MemberService memberService;

    @KafkaListener(topics = "user.upload.pfp", groupId = "senpai-main-group")
    public void consumeUploadPfp(UserUploadPfPEvent event){
        log.info("[Kafka] Got event for 'user.upload.pfp' for user ID: {}", event.getUserId());
        try {
            memberService.setPfp(event);
            log.info("[Kafka] Successfully updated pfp for ID: {}", event.getUserId());
        } catch (Exception e) {
            log.error("[Kafka] Error at processing 'user.upload.pfp' for user: {}. Грешка: {}", event.getUserId(), e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "user.registered", groupId = "senpai-main-group")
    public void consumeUserRegistered(UserRegisteredEvent event){
        log.info("[Kafka] Got event for 'user.registered' за потребител: {}", event.getUsername());
        try {
            memberService.createMember(event);
            log.info("[Kafka] Successfully created member: {}", event.getUsername());
        } catch (Exception e) {
            log.error("[Kafka] Error at processing 'user.registered' for user: {}. Грешка: {}", event.getUsername(), e.getMessage(), e);
        }
    }
}
