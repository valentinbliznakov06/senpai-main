package bg.senpai_main.services;

import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryResponseInfoDTO;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryUpsertDTO;
import bg.senpai_main.entities.WatchHistory;
import bg.senpai_main.responses.WatchHistoryResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface WatchHistoryService {

    WatchHistory addOrUpdateHistory(UUID memberId, WatchHistoryUpsertDTO dto);

    WatchHistoryResponseDto getHistory(UUID memberId, Pageable pageable);

    void delete(UUID historyId, UUID memberId);

    void deleteAll(UUID memberId);

}
