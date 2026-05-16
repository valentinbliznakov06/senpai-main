package bg.senpai_main.dtos.favoriteDtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteAddRequestDto {
    private UUID animeId;
    private String hiAnimeId;
}
