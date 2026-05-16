package bg.senpai_main.dtos.favoriteDtos;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteAnimeResponseInfoDto {
    private UUID id;
    private UUID animeId;
    private String hiAnimeId;
}
