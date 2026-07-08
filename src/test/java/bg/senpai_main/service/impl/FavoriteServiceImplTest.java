package bg.senpai_main.service.impl;

import bg.senpai_main.clients.AnimeClient;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAddRequestDto;
import bg.senpai_main.entities.Favorite;
import bg.senpai_main.entities.Member;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.FavoriteRepository;
import bg.senpai_main.exceptions.EntityAlreadyExistException;
import bg.senpai_main.responses.FavoriteAnimeResponseDto;
import bg.senpai_main.services.MemberService;
import bg.senpai_main.services.impl.FavoriteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.AccessDeniedException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private MemberService memberService;

    @Mock
    private AnimeClient animeClient;

    @Mock
    private StringRedisTemplate redisTemplate;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private UUID memberId;
    private UUID animeId;
    private UUID favoriteId;
    private Member mockMember;
    private Favorite mockFavorite;

    @BeforeEach
    void setUp() {
        memberId = UUID.randomUUID();
        animeId = UUID.randomUUID();
        favoriteId = UUID.randomUUID();

        mockMember = new Member();
        mockMember.setId(memberId);

        mockFavorite = Favorite.builder()
                .id(favoriteId)
                .member(mockMember)
                .animeId(animeId)
                .hiAnimeId("hi-anime-123")
                .build();
    }

    @Test
    void addToFavorites_Success_ShouldSaveAndClearCache() {

        FavoriteAddRequestDto dto = new FavoriteAddRequestDto(animeId, "hi-anime-123");

        when(animeClient.animeExists(animeId)).thenReturn(true);
        when(memberService.findById(memberId)).thenReturn(mockMember);
        when(favoriteRepository.existsByMemberAndAnimeId(mockMember, animeId)).thenReturn(false);
        when(favoriteRepository.save(any(Favorite.class))).thenReturn(mockFavorite);
        when(redisTemplate.keys(anyString())).thenReturn(Collections.singleton("fav_cache_key"));

        Favorite result = favoriteService.addToFavorites(memberId, dto);

        assertNotNull(result);
        assertEquals(favoriteId, result.getId());
        verify(favoriteRepository, times(1)).save(any(Favorite.class));
        verify(redisTemplate, times(1)).delete(any(Set.class));
    }

    @Test
    void addToFavorites_AnimeNotFound_ShouldThrowException() {
        FavoriteAddRequestDto dto = new FavoriteAddRequestDto(animeId, "hi-anime-123");
        when(animeClient.animeExists(animeId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> favoriteService.addToFavorites(memberId, dto));
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    @Test
    void addToFavorites_AlreadyExists_ShouldThrowException() {
        FavoriteAddRequestDto dto = new FavoriteAddRequestDto(animeId, "hi-anime-123");

        when(animeClient.animeExists(animeId)).thenReturn(true);
        when(memberService.findById(memberId)).thenReturn(mockMember);
        when(favoriteRepository.existsByMemberAndAnimeId(mockMember, animeId)).thenReturn(true);

        assertThrows(EntityAlreadyExistException.class, () -> favoriteService.addToFavorites(memberId, dto));
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    @Test
    void removeFavourite_Success_ShouldDeleteAndClearCache() {
        when(favoriteRepository.findById(favoriteId)).thenReturn(Optional.of(mockFavorite));
        when(redisTemplate.keys(anyString())).thenReturn(new HashSet<>());

        favoriteService.removeFavourite(memberId, favoriteId);

        verify(favoriteRepository, times(1)).delete(mockFavorite);
        verify(redisTemplate, times(1)).keys(anyString());
    }

    @Test
    void removeFavourite_NotFound_ShouldThrowException() {
        when(favoriteRepository.findById(favoriteId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> favoriteService.removeFavourite(memberId, favoriteId));
        verify(favoriteRepository, never()).delete(any(Favorite.class));
    }

    @Test
    void removeFavourite_Unauthorized_ShouldThrowAccessDeniedException() {
        UUID foreignMemberId = UUID.randomUUID();
        when(favoriteRepository.findById(favoriteId)).thenReturn(Optional.of(mockFavorite));

        assertThrows(AccessDeniedException.class, () -> favoriteService.removeFavourite(foreignMemberId, favoriteId));
        verify(favoriteRepository, never()).delete(any(Favorite.class));
    }


    @Test
    void getFavoritesAnimesByMember_Success_ShouldReturnPaginatedFavorites() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Favorite> favoritePage = new PageImpl<>(List.of(mockFavorite), pageable, 1);

        when(memberService.existsById(memberId)).thenReturn(true);
        when(favoriteRepository.findByMember_Id(eq(memberId), any(Pageable.class))).thenReturn(favoritePage);

        FavoriteAnimeResponseDto response = favoriteService.getFavoritesAnimesByMember(memberId, pageable);

        assertNotNull(response);
        assertNotNull(response.getAnimes());
        assertEquals(1, response.getAnimes().size());
        verify(favoriteRepository, times(1)).findByMember_Id(memberId, pageable);
    }

    @Test
    void getFavoritesAnimesByMember_MemberNotFound_ShouldThrowException() {
        Pageable pageable = PageRequest.of(0, 10);
        when(memberService.existsById(memberId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> favoriteService.getFavoritesAnimesByMember(memberId, pageable));
    }

    @Test
    void findById_ShouldReturnOptionalFavorite() {
        when(favoriteRepository.findById(favoriteId)).thenReturn(Optional.of(mockFavorite));

        Optional<Favorite> result = favoriteService.findById(favoriteId);

        assertTrue(result.isPresent());
        assertEquals(favoriteId, result.get().getId());
    }
}
