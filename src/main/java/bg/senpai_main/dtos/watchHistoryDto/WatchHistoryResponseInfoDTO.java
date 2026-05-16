package bg.senpai_main.dtos.watchHistoryDto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WatchHistoryResponseInfoDTO {
    private UUID id;
    private String hiAnimeId;
    private UUID animeId;
    private LocalDateTime updatedOn;
}
