package bg.senpai_main.services;

import bg.senpai_main.entities.Member;

import com.valka.notification.avro.UserUploadPfPEvent;
import com.valka.notification.avro.UserRegisteredEvent;
import com.valka.notification.avro.UserUpdatedEvent;

import java.util.Optional;
import java.util.UUID;

public interface MemberService {

    Member createMember(UserRegisteredEvent event);

    Member setPfp(UserUploadPfPEvent event);

    Member updateMember(UserUpdatedEvent event);

    Member findById(UUID memberId);

    boolean existsById(UUID memberId);
}
