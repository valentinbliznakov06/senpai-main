package bg.senpai_main.responses;

import bg.senpai_main.dtos.watchHistoryDto.WatchHistoryResponseInfoDTO;
import bg.senpai_main.entities.WatchHistory;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
public class WatchHistoryResponseDto extends GlobalContentResponseDto<WatchHistory> {
    private List<WatchHistoryResponseInfoDTO> watchHistoryResponseInfoDtoList;

    public WatchHistoryResponseDto(Page<WatchHistory> page, List<WatchHistoryResponseInfoDTO> watchHistoryResponseInfoDtoList) {
        super(page);
        this.watchHistoryResponseInfoDtoList = watchHistoryResponseInfoDtoList;
    }
}
