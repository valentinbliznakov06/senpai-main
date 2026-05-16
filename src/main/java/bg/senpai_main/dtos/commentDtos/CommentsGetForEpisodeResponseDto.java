package bg.senpai_main.dtos.commentDtos;

import bg.senpai_main.dtos.AuthorDTO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentsGetForEpisodeResponseDto {
    private UUID id;
    private AuthorDTO commentAuthor;
    private String content;
    private UUID episodeId;
    private LocalDateTime createdOn;
}
