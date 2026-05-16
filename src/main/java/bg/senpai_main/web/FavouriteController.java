package bg.senpai_main.web;

import bg.senpai_main.configs.MemberData;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAddRequestDto;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAnimeResponseInfoDto;
import bg.senpai_main.dtos.favoriteDtos.FavouriteAddResponseDto;
import bg.senpai_main.entities.Favorite;
import bg.senpai_main.responses.FavoriteAnimeResponseDto;
import bg.senpai_main.services.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/favourite")
@RequiredArgsConstructor
public class FavouriteController {
    private final FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<?> getFavAnime(@AuthenticationPrincipal MemberData memberData,
                                         @RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "5") int size){
        Page<Favorite> favorites = favoriteService.getFavoritesAnimesByMember(
                memberData.getUserId(),
                PageRequest.of(
                        Math.max(0, page - 1),
                        Math.max(1, size),
                        Sort.by("id").descending())
        );

        List<FavoriteAnimeResponseInfoDto> animeList = favorites.map(favorite -> {
            UUID id = favorite.getId();
            UUID animeId = favorite.getAnimeId();
            String hiAnimeId = favorite.getHiAnimeId();

            return FavoriteAnimeResponseInfoDto
                    .builder()
                    .animeId(animeId)
                    .hiAnimeId(hiAnimeId)
                    .id(id)
                    .build();
        }).toList();

        FavoriteAnimeResponseDto responseDto = new FavoriteAnimeResponseDto(
                favorites,
                animeList
        );

        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFavAnime(@PathVariable UUID id){
        return ResponseEntity.ok(favoriteService.findById(id).orElseThrow(() -> new IllegalArgumentException("Fav anime not found")));
    }

    @PostMapping
    public ResponseEntity<FavouriteAddResponseDto> addFavAnime(@AuthenticationPrincipal MemberData memberData,
                                                               @RequestBody FavoriteAddRequestDto favoriteAddRequestDto){
        Favorite favorite = favoriteService.addToFavorites(memberData.getUserId(), favoriteAddRequestDto);

        FavouriteAddResponseDto favouriteAddResponseDto = FavouriteAddResponseDto
                .builder()
                .id(favorite.getId())
                .success(true)
                .statusCode(200)
                .build();

        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(favorite.getId()).toUri();

        return ResponseEntity.created(location).body(favouriteAddResponseDto);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> removeFavourite(@AuthenticationPrincipal MemberData memberData, @PathVariable("id") UUID id){
        favoriteService.removeFavourite(memberData.getUserId(), id);
        return ResponseEntity.ok("Favourite entry deleted");
    }

}
