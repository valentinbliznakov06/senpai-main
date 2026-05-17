package bg.senpai_main.responses;


import bg.senpai_main.dtos.PageResponse;
import bg.senpai_main.dtos.commentDtos.CommentsGetForEpisodeResponseDto;
import bg.senpai_main.entities.Comment;
import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CommentsForEpisodeResponseDto extends PageResponse {
    private List<CommentsGetForEpisodeResponseDto> comments;
    private boolean isUserLogged;

    public CommentsForEpisodeResponseDto(PageResponse page, List<CommentsGetForEpisodeResponseDto> comments, boolean isUserLogged) {
        super(page);
        this.comments = comments;
        this.isUserLogged = isUserLogged;
    }

    public CommentsForEpisodeResponseDto(PageResponse page, List<CommentsGetForEpisodeResponseDto> comments) {
        super(page);
        this.comments = comments;
    }
}
