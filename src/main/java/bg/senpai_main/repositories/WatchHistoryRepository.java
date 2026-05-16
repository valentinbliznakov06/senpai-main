package bg.senpai_main.repositories;

import bg.senpai_main.entities.WatchHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.lang.ScopedValue;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WatchHistoryRepository extends JpaRepository<WatchHistory, UUID> {
    Page<WatchHistory> findByMember_Id(UUID memberId, Pageable pageable);

    void deleteAllByMember_Id(UUID memberId);

    Optional<WatchHistory> findByMember_IdAndAnimeId(UUID memberId, UUID animeId);
}
