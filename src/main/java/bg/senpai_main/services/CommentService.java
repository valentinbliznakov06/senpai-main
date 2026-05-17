package bg.senpai_main.services;

import bg.senpai_main.dtos.commentDtos.*;
import bg.senpai_main.entities.Comment;
import bg.senpai_main.responses.CommentsForEpisodeResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommentService {

    Comment addComment(UUID id, CommentAddRequestDto dto);

    void removeComment(UUID memberId, UUID commentId);

    Comment updateComment(UUID commentEditor, CommentChangeRequestDto commentChangeRequestDto);


    @Transactional(readOnly = true)
    CommentsForEpisodeResponseDto getCommentsForEpisode(UUID episodeId, Pageable pageable);
    Optional<Comment> getById(UUID commentId);

    Page<Comment> findAll(Pageable pageable);


    List<Comment> findFilteredComments(CommentFilterRequestDTO dto);

}
