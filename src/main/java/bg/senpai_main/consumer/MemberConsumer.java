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
    public void consumeUploadPfp(UserUploadPfPEvent event) {
        log.info("[Kafka] Got event for 'user.upload.pfp' for user ID: {}", event.getUserId());

        memberService.setPfp(event);

        log.info("[Kafka] Successfully processed 'user.upload.pfp' for ID: {}", event.getUserId());
    }

    @KafkaListener(topics = "user.registered", groupId = "senpai-main-group")
    public void consumeUserRegistered(UserRegisteredEvent event) {
        log.info("[Kafka] Got event for 'user.registered' for user: {}", event.getUsername());

        memberService.createMember(event);

        log.info("[Kafka] Successfully processed 'user.registered' for user: {}", event.getUsername());
    }
}
