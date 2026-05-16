package bg.senpai_main.dtos.watchHistoryDto;

import bg.senpai_main.dtos.AuthorDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
public class WatchHistoryUpsertResponseDTO {
    private UUID id;
    private String hiAnimeId;
    private UUID animeId;
    private LocalDateTime updatedOn;
}
