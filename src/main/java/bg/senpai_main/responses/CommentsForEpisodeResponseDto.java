package bg.senpai_main.responses;


import bg.senpai_main.dtos.commentDtos.CommentsGetForEpisodeResponseDto;
import bg.senpai_main.entities.Comment;
import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
public class CommentsForEpisodeResponseDto extends GlobalContentResponseDto<Comment>{
    private List<CommentsGetForEpisodeResponseDto> comments;
    private boolean isUserLogged;

    public CommentsForEpisodeResponseDto(Page<Comment> page, List<CommentsGetForEpisodeResponseDto> comments, boolean isUserLogged) {
        super(page);
        this.comments = comments;
        this.isUserLogged = isUserLogged;
    }
}
