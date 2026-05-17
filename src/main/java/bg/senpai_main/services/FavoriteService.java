package bg.senpai_main.services;

import bg.senpai_main.dtos.favoriteDtos.FavoriteAddRequestDto;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAnimeResponseInfoDto;
import bg.senpai_main.entities.Favorite;
import bg.senpai_main.responses.FavoriteAnimeResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface FavoriteService {

    Favorite addToFavorites(UUID memberId, FavoriteAddRequestDto favoriteAddRequestDto);

    void removeFavourite(UUID memberId, UUID favouriteId);

    FavoriteAnimeResponseDto getFavoritesAnimesByMember(UUID memberId, Pageable pageable);

    Optional<Favorite> findById(UUID id);
}
