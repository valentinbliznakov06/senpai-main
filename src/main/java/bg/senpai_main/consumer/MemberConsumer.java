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
@Slf4j // Слагаме това за логването
public class MemberConsumer {
    private final MemberService memberService;

    @KafkaListener(topics = "user.upload.pfp", groupId = "senpai-main-group")
    public void consumeUploadPfp(UserUploadPfPEvent event){
        log.info("📥 [Kafka] Получено събитие 'user.upload.pfp' за потребител ID: {}", event.getUserId());
        try {
            memberService.setPfp(event);
            log.info("✅ [Kafka] Успешно обновена профилна снимка за потребител ID: {}", event.getUserId());
        } catch (Exception e) {
            log.error("❌ [Kafka] Грешка при обработка на 'user.upload.pfp' за потребител ID: {}. Грешка: {}", event.getUserId(), e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "user.registered", groupId = "senpai-main-group")
    public void consumeUserRegistered(UserRegisteredEvent event){
        log.info("📥 [Kafka] Получено събитие 'user.registered' за потребител: {}", event.getUsername());
        try {
            memberService.createMember(event);
            log.info("✅ [Kafka] Успешно създаден нов член в базата: {}", event.getUsername());
        } catch (Exception e) {
            log.error("❌ [Kafka] Грешка при обработка на 'user.registered' за потребител: {}. Грешка: {}", event.getUsername(), e.getMessage(), e);
        }
    }
}
