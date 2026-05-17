package bg.senpai_main.services.impl;

import bg.senpai_main.clients.AnimeClient;
import bg.senpai_main.configs.RedisConfig;
import bg.senpai_main.configs.RedisValue;
import bg.senpai_main.dtos.AuthorDTO;
import bg.senpai_main.dtos.PageResponse;
import bg.senpai_main.dtos.commentDtos.*;
import bg.senpai_main.entities.Comment;
import bg.senpai_main.entities.Member;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.CommentRepository;
import bg.senpai_main.responses.CommentsForEpisodeResponseDto;
import bg.senpai_main.services.CommentService;
import bg.senpai_main.services.MemberService;
import bg.senpai_main.specification.CommentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate; // 1. Внасяме правилния темплейт
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final MemberService memberService;
    private final AnimeClient animeClient;
    private final StringRedisTemplate redisTemplate;

    @Override
    public Comment addComment(UUID memberId, CommentAddRequestDto dto) {
        Member member = memberService.findById(memberId);

        Boolean existsEpisode = animeClient.episodeExists(dto.getEpisodeId());

        if (!Boolean.TRUE.equals(existsEpisode)) {
            throw new EntityNotFoundException("Episode not found");
        }

        Comment comment = Comment.builder()
                .content(dto.getContent())
                .member(member)
                .episodeId(dto.getEpisodeId())
                .build();

        Comment savedComment = commentRepository.save(comment);

        this.clearCommentsCacheForEpisode(dto.getEpisodeId());

        return savedComment;
    }

    @Override
    public void removeComment(UUID memberId, UUID commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found"));

        if (!comment.getMember().getId().equals(memberId)) {
            throw new AccessDeniedException("Unauthorized delete");
        }

        commentRepository.delete(comment);

        this.clearCommentsCacheForEpisode(comment.getEpisodeId());
    }

    @Override
    public Comment updateComment(UUID commentEditorId, CommentChangeRequestDto dto) {
        Comment foundCommentToChange = commentRepository.findById(dto.getCommentId())
                .orElseThrow(() -> new EntityNotFoundException("Comment already deleted"));

        if (!foundCommentToChange.getMember().getId().equals(commentEditorId)) {
            throw new AccessDeniedException("Unauthorized delete");
        }

        foundCommentToChange.setContent(dto.getNewContent());
        Comment updatedComment = commentRepository.save(foundCommentToChange);

        this.clearCommentsCacheForEpisode(updatedComment.getEpisodeId());

        return updatedComment;
    }

    @Transactional(readOnly = true)
    @Override
    @Cacheable(
            value = RedisValue.Values.COMMENTS_BY_EPISODE,
            key = "#episodeId + ':' + #pageable.pageNumber + ':' + #pageable.pageSize"
    )
    public CommentsForEpisodeResponseDto getCommentsForEpisode(UUID episodeId, Pageable pageable) {
        Boolean existsEpisode = animeClient.episodeExists(episodeId);

        if (!Boolean.TRUE.equals(existsEpisode)) {
            throw new EntityNotFoundException("Episode not found");
        }

        Page<CommentsGetForEpisodeResponseDto> commentsDtos = commentRepository.findByEpisodeId(episodeId, pageable)
                .map(comment -> CommentsGetForEpisodeResponseDto.builder()
                        .id(comment.getId())
                        .content(comment.getContent())
                        .episodeId(comment.getEpisodeId())
                        .createdOn(comment.getCreatedOn())
                        .commentAuthor(AuthorDTO.from(comment.getMember()))
                        .build()
                );

        PageResponse page = PageResponse.from(commentsDtos);

        return new CommentsForEpisodeResponseDto(page, commentsDtos.getContent());
    }

    @Override
    public Optional<Comment> getById(UUID commentId) {
        return commentRepository.findById(commentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Comment> findAll(Pageable pageable) {
        return commentRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Comment> findFilteredComments(CommentFilterRequestDTO dto) {
        return commentRepository.findAll(
                Specification.where(CommentSpecification.hasId(dto.getCommentId().orElse(null)))
                        .and(CommentSpecification.contentLike(dto.getContent().orElse(null)))
                        .and(CommentSpecification.createdOn(dto.getCreatedOn().orElse(null)))
                        .and(CommentSpecification.updatedOn(dto.getUpdateOn().orElse(null)))
                        .and(CommentSpecification.hasMemberUsername(dto.getUsername().orElse(null)))
                        .and(CommentSpecification.hasEpisodeId(dto.getEpisodeId().orElse(null)))
        );
    }

    private void clearCommentsCacheForEpisode(UUID episodeId) {
        String cachePattern = RedisValue.Values.COMMENTS_BY_EPISODE + "::" + episodeId + ":*";
        Set<String> keys = redisTemplate.keys(cachePattern);

        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
