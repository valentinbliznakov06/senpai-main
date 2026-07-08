package bg.senpai_main.repositories;

import bg.senpai.common.entity.FailedKafkaEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface FailedKafkaEventRepository extends JpaRepository<FailedKafkaEvent, UUID> {
}

