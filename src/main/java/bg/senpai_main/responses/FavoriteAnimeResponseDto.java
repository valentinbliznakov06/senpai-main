package bg.senpai_main.responses;

import bg.senpai_main.dtos.PageResponse;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAnimeResponseInfoDto;
import bg.senpai_main.entities.Favorite;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class FavoriteAnimeResponseDto extends PageResponse {
    private List<FavoriteAnimeResponseInfoDto> animes;

    public FavoriteAnimeResponseDto(PageResponse page, List<FavoriteAnimeResponseInfoDto> animes) {
        super(page);
        this.animes = animes;
    }
}
