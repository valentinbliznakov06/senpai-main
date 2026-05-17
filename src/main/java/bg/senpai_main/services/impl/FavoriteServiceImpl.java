package bg.senpai_main.services.impl;

import bg.senpai_main.clients.AnimeClient;
import bg.senpai_main.configs.RedisConfig;
import bg.senpai_main.configs.RedisValue;
import bg.senpai_main.dtos.PageResponse;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAddRequestDto;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAnimeResponseInfoDto; // Увери се, че импортът е тук
import bg.senpai_main.entities.Favorite;
import bg.senpai_main.entities.Member;
import bg.senpai_main.exceptions.EntityAlreadyExistException;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.FavoriteRepository;
import bg.senpai_main.responses.FavoriteAnimeResponseDto;
import bg.senpai_main.services.FavoriteService;
import bg.senpai_main.services.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate; // Инжектираме го за лазерното триене
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final MemberService memberService;
    private final AnimeClient animeClient;
    private final StringRedisTemplate redisTemplate; // Добавено

    @Override
    public Favorite addToFavorites(UUID memberId, FavoriteAddRequestDto dto) {

        if (!Boolean.TRUE.equals(animeClient.animeExists(dto.getAnimeId()))) {
            throw new EntityNotFoundException("Anime not found");
        }

        Member member = memberService.findById(memberId);

        if (favoriteRepository.existsByMemberAndAnimeId(member, dto.getAnimeId())) {
            throw new EntityAlreadyExistException("Anime already in favorites!");
        }

        Favorite favorite = Favorite.builder()
                .member(member)
                .animeId(dto.getAnimeId())
                .hiAnimeId(dto.getHiAnimeId())
                .build();

        Favorite savedFavorite = favoriteRepository.save(favorite);

        this.clearFavoritesCacheForMember(memberId);

        return savedFavorite;
    }

    @Override
    public void removeFavourite(UUID memberId, UUID favouriteId) {
        Favorite favorite = favoriteRepository.findById(favouriteId)
                .orElseThrow(() -> new EntityNotFoundException("Favourite not found"));

        if (favorite.getMember().getId().compareTo(memberId) != 0) {
            throw new AccessDeniedException("Unauthorized delete");
        }

        favoriteRepository.delete(favorite);

        this.clearFavoritesCacheForMember(memberId);
    }


    @Transactional(readOnly = true)
    @Cacheable(
            value = RedisValue.Values.FAVORITES_BY_MEMBER,
            key = "#memberId + ':' + #pageable.pageNumber + ':' + #pageable.pageSize"
    )
    @Override
    public FavoriteAnimeResponseDto getFavoritesAnimesByMember(UUID memberId, Pageable pageable) {
        if (!memberService.existsById(memberId)) {
            throw new EntityNotFoundException("Member not found!");
        }

        Page<FavoriteAnimeResponseInfoDto> favoritesPage = favoriteRepository.findByMember_Id(memberId, pageable).map(favorite -> FavoriteAnimeResponseInfoDto.builder()
                .id(favorite.getId())
                .animeId(favorite.getAnimeId())
                .hiAnimeId(favorite.getHiAnimeId())
                .build()
        );

        PageResponse pageResponse = PageResponse.from(favoritesPage);
        return new FavoriteAnimeResponseDto(pageResponse, favoritesPage.getContent());
    }

    @Override
    public Optional<Favorite> findById(UUID id) {
        return favoriteRepository.findById(id);
    }

    private void clearFavoritesCacheForMember(UUID memberId) {
        String cachePattern = RedisValue.Values.FAVORITES_BY_MEMBER + "::" + memberId + ":*";
        Set<String> keys = redisTemplate.keys(cachePattern);

        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
