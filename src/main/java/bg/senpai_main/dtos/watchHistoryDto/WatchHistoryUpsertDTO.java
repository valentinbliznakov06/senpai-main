package bg.senpai_main.dtos.watchHistoryDto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class WatchHistoryUpsertDTO {
    private String hiAnimeId;
    private UUID animeId;
}
