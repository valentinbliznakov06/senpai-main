package bg.senpai_main.responses;

import bg.senpai_main.dtos.commentDtos.CommentsGetForEpisodeResponseDto;
import bg.senpai_main.entities.Comment;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
public class CommentsFindAllResponseDto extends GlobalContentResponseDto<Comment> {
    private List<CommentsGetForEpisodeResponseDto> comments;

    public CommentsFindAllResponseDto(Page<Comment> page, List<CommentsGetForEpisodeResponseDto> comments) {
        super(page);
        this.comments = comments;
    }
}
