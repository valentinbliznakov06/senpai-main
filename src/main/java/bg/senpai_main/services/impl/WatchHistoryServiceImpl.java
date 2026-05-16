package bg.senpai_main.services.impl;

import bg.senpai_main.clients.AnimeClient;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryUpsertDTO;
import bg.senpai_main.entities.Member;
import bg.senpai_main.entities.WatchHistory;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.WatchHistoryRepository;
import bg.senpai_main.services.MemberService;
import bg.senpai_main.services.WatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WatchHistoryServiceImpl implements WatchHistoryService {

    private final WatchHistoryRepository watchHistoryRepository;
    private final MemberService memberService;
    private final AnimeClient animeClient;

    @Override
    public WatchHistory addOrUpdateHistory(UUID memberId, WatchHistoryUpsertDTO dto) {
        Member member = memberService.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if(!Boolean.TRUE.equals(animeClient.animeExists(dto.getAnimeId()))){
            throw new EntityNotFoundException("Episode not found");
        }

        WatchHistory existing = watchHistoryRepository
                .findByMember_IdAndAnimeId(memberId, dto.getAnimeId())
                .orElse(null);

        if (existing != null) {
            existing.setUpdatedOn(LocalDateTime.now());
            return watchHistoryRepository.save(existing);
        } else {
            WatchHistory newEntry = WatchHistory.builder()
                    .member(member)
                    .animeId(dto.getAnimeId())
                    .updatedOn(LocalDateTime.now())
                    .hiAnimeId(dto.getHiAnimeId())
                    .build();

            return watchHistoryRepository.save(newEntry);
        }
    }

    @Override
    public Page<WatchHistory> getHistory(UUID memberId, Pageable pageable) {
        return watchHistoryRepository.findByMember_Id(memberId, pageable /*PageRequest.of(page, size)*/);
    }

    @Override
    public void delete(UUID historyId, UUID memberId) {
        WatchHistory history = watchHistoryRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("History entry not found"));

        if (history.getMember().getId().compareTo(memberId) != 0) {
            throw new RuntimeException("Unauthorized delete");
        }

        watchHistoryRepository.delete(history);
    }

    @Override
    public void deleteAll(UUID memberId) {
        watchHistoryRepository.deleteAllByMember_Id(memberId);
    }
}
