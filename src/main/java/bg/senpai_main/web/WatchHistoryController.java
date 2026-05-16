package bg.senpai_main.web;

import bg.senpai_main.configs.MemberData;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryResponseInfoDTO;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryUpsertDTO;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryUpsertResponseDTO;
import bg.senpai_main.entities.WatchHistory;
import bg.senpai_main.responses.WatchHistoryResponseDto;
import bg.senpai_main.services.WatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
public class WatchHistoryController {

    private final WatchHistoryService watchHistoryService;

    @GetMapping
    public ResponseEntity<?> getWatchHistory(
            @AuthenticationPrincipal MemberData memberData,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Page<WatchHistory> historyPage = watchHistoryService.getHistory(memberData.getUserId(),
                        PageRequest.of(
                                Math.max(0, page - 1),
                                Math.max(1, size)
                        )
                );

        List<WatchHistoryResponseInfoDTO> infoList = historyPage.map(history ->
                        WatchHistoryResponseInfoDTO.builder()
                                .id(history.getId())
                                .hiAnimeId(history.getHiAnimeId())
                                .animeId(history.getAnimeId())
                                .updatedOn(history.getUpdatedOn())
                                .build()
                ).toList();

        WatchHistoryResponseDto responseDto =
                new WatchHistoryResponseDto(historyPage, infoList);

        return ResponseEntity.ok(responseDto);
    }

    @PutMapping()
    public ResponseEntity<WatchHistoryUpsertResponseDTO> addToHistory(@AuthenticationPrincipal MemberData memberData,
                                                                      @RequestBody WatchHistoryUpsertDTO dto) {
        WatchHistory watchHistory = watchHistoryService.addOrUpdateHistory(memberData.getUserId(), dto);

        WatchHistoryUpsertResponseDTO dtoResponse = WatchHistoryUpsertResponseDTO.builder()
                .id(watchHistory.getId())
                .hiAnimeId(watchHistory.getHiAnimeId())
                .animeId(watchHistory.getAnimeId())
                .updatedOn(watchHistory.getUpdatedOn())
                .build();


        return ResponseEntity.ok(dtoResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEntry(
            @AuthenticationPrincipal MemberData memberData,
            @PathVariable UUID id
    ) {
        watchHistoryService.delete(id, memberData.getUserId());
        return ResponseEntity.ok("History entry deleted");
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearAllHistory(
            @AuthenticationPrincipal MemberData memberData
    ) {
        watchHistoryService.deleteAll(memberData.getUserId());
        return ResponseEntity.ok("All watch history cleared");
    }
}