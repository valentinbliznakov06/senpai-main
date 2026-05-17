package bg.senpai_main.responses;

import bg.senpai_main.dtos.PageResponse;
import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryResponseInfoDTO;
import bg.senpai_main.entities.WatchHistory;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class WatchHistoryResponseDto extends PageResponse {
    private List<WatchHistoryResponseInfoDTO> watchHistoryResponseInfoDtoList;

    public WatchHistoryResponseDto(PageResponse page, List<WatchHistoryResponseInfoDTO> watchHistoryResponseInfoDtoList) {
        super(page);
        this.watchHistoryResponseInfoDtoList = watchHistoryResponseInfoDtoList;
    }
}
