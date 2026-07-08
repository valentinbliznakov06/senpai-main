package bg.senpai_main.dtos.commentDtos;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentFilterRequestDTO {
    private Optional<UUID> commentId = Optional.empty();
    private Optional<String> content = Optional.empty();
    private Optional<String> username = Optional.empty();
    private Optional<String> episodeId = Optional.empty();
    private Optional<String> animeTitle= Optional.empty();
    private Optional<LocalDateTime> createdOn = Optional.empty();
    private Optional<LocalDateTime> updateOn = Optional.empty();

}
