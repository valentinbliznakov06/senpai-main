package bg.senpai_main.services.impl;

import bg.senpai_main.clients.AnimeClient;
import bg.senpai_main.configs.RedisValue;
import bg.senpai_main.dtos.PageResponse;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryResponseInfoDTO;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryUpsertDTO;
import bg.senpai_main.entities.Member;
import bg.senpai_main.entities.WatchHistory;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.WatchHistoryRepository;
import bg.senpai_main.responses.WatchHistoryResponseDto;
import bg.senpai_main.services.MemberService;
import bg.senpai_main.services.WatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WatchHistoryServiceImpl implements WatchHistoryService {

    private final WatchHistoryRepository watchHistoryRepository;
    private final MemberService memberService;
    private final AnimeClient animeClient;
    private final StringRedisTemplate redisTemplate;

    @Override
    public WatchHistory addOrUpdateHistory(UUID memberId, WatchHistoryUpsertDTO dto) {
        Member member = memberService.findById(memberId);

        if(!Boolean.TRUE.equals(animeClient.animeExists(dto.getAnimeId()))){
            throw new EntityNotFoundException("Episode not found");
        }

        WatchHistory existing = watchHistoryRepository
                .findByMember_IdAndAnimeId(memberId, dto.getAnimeId())
                .orElse(null);

        if (existing != null) {
            existing.setUpdatedOn(LocalDateTime.now());
            deleteCacheForWatchHistoryByMember(memberId);
            return watchHistoryRepository.save(existing);
        } else {
            WatchHistory newEntry = WatchHistory.builder()
                    .member(member)
                    .animeId(dto.getAnimeId())
                    .updatedOn(LocalDateTime.now())
                    .hiAnimeId(dto.getHiAnimeId())
                    .build();

            deleteCacheForWatchHistoryByMember(memberId);
            return watchHistoryRepository.save(newEntry);
        }
    }

    @Override
    @Cacheable(value = RedisValue.Values.WATCH_HISTORY_BY_MEMBER, key = "#memberId + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public WatchHistoryResponseDto getHistory(UUID memberId, Pageable pageable) {

        Page<WatchHistoryResponseInfoDTO> historyPage = watchHistoryRepository.findByMember_Id(memberId, pageable)
                .map(history ->
                        WatchHistoryResponseInfoDTO.builder()
                                .id(history.getId())
                                .hiAnimeId(history.getHiAnimeId())
                                .animeId(history.getAnimeId())
                                .updatedOn(history.getUpdatedOn())
                                .build()
                );
        PageResponse pageResponse = PageResponse.from(historyPage);

        return new WatchHistoryResponseDto(pageResponse, historyPage.getContent());
    }

    @Override
    public void delete(UUID historyId, UUID memberId) {
        WatchHistory history = watchHistoryRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("History entry not found"));

        if (history.getMember().getId().compareTo(memberId) != 0) {
            throw new AccessDeniedException("Unauthorized delete");
        }

        deleteCacheForWatchHistoryByMember(memberId);
        watchHistoryRepository.delete(history);
    }

    @Override
    public void deleteAll(UUID memberId) {
        deleteCacheForWatchHistoryByMember(memberId);
        watchHistoryRepository.deleteAllByMember_Id(memberId);
    }

    private void deleteCacheForWatchHistoryByMember(UUID memberId){
        String key = RedisValue.Values.WATCH_HISTORY_BY_MEMBER + "::" + memberId + ":*";
        Set<String> keys = redisTemplate.keys(key);

        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
