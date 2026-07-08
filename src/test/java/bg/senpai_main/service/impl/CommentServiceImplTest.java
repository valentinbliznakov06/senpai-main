package bg.senpai_main.service.impl;

import bg.senpai_main.clients.AnimeClient;
import bg.senpai_main.dtos.commentDtos.*;
import bg.senpai_main.entities.Comment;
import bg.senpai_main.entities.Member;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.CommentRepository;
import bg.senpai_main.responses.CommentsForEpisodeResponseDto;
import bg.senpai_main.services.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.AccessDeniedException;
import bg.senpai_main.services.impl.CommentServiceImpl;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private MemberService memberService;

    @Mock
    private AnimeClient animeClient;

    @Mock
    private StringRedisTemplate redisTemplate;

    @InjectMocks
    private CommentServiceImpl commentService;

    private UUID memberId;
    private UUID episodeId;
    private UUID commentId;
    private Member mockMember;
    private Comment mockComment;

    @BeforeEach
    void setUp() {
        memberId = UUID.randomUUID();
        episodeId = UUID.randomUUID();
        commentId = UUID.randomUUID();

        mockMember = new Member();
        mockMember.setId(memberId);
        mockMember.setUsername("testUser");

        mockComment = Comment.builder()
                .id(commentId)
                .content("Original Content")
                .member(mockMember)
                .episodeId(episodeId)
                .createdOn(LocalDateTime.now())
                .build();
    }


    @Test
    void addComment_Success_ShouldSaveAndClearCache() {
        CommentAddRequestDto dto = new CommentAddRequestDto();
        dto.setEpisodeId(episodeId);
        dto.setContent("New Comment");

        when(memberService.findById(memberId)).thenReturn(mockMember);
        when(animeClient.episodeExists(episodeId)).thenReturn(true);
        when(commentRepository.save(any(Comment.class))).thenReturn(mockComment);
        when(redisTemplate.keys(anyString())).thenReturn(Collections.singleton("cache_key"));

        Comment result = commentService.addComment(memberId, dto);

        assertNotNull(result);
        assertEquals(commentId, result.getId());
        verify(commentRepository, times(1)).save(any(Comment.class));
        verify(redisTemplate, times(1)).delete(any(Set.class));
    }

    @Test
    void addComment_EpisodeNotFound_ShouldThrowException() {
        CommentAddRequestDto dto = new CommentAddRequestDto();
        dto.setEpisodeId(episodeId);

        when(memberService.findById(memberId)).thenReturn(mockMember);
        when(animeClient.episodeExists(episodeId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> commentService.addComment(memberId, dto));
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void removeComment_Success_ShouldDeleteAndClearCache() {
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(mockComment));
        when(redisTemplate.keys(anyString())).thenReturn(new HashSet<>());

        commentService.removeComment(memberId, commentId);

        verify(commentRepository, times(1)).delete(mockComment);
        verify(redisTemplate, times(1)).keys(anyString());
    }

    @Test
    void removeComment_CommentNotFound_ShouldThrowException() {
        when(commentRepository.findById(commentId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> commentService.removeComment(memberId, commentId));
    }

    @Test
    void removeComment_Unauthorized_ShouldThrowAccessDeniedException() {
        UUID foreignMemberId = UUID.randomUUID();
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(mockComment));

        assertThrows(AccessDeniedException.class, () -> commentService.removeComment(foreignMemberId, commentId));
        verify(commentRepository, never()).delete(any(Comment.class));
    }


    @Test
    void updateComment_Success_ShouldUpdateAndClearCache() {
        CommentChangeRequestDto dto = new CommentChangeRequestDto();
        dto.setCommentId(commentId);
        dto.setNewContent("Updated Content");

        when(commentRepository.findById(commentId)).thenReturn(Optional.of(mockComment));
        when(commentRepository.save(mockComment)).thenReturn(mockComment);

        Comment result = commentService.updateComment(memberId, dto);

        assertNotNull(result);
        assertEquals("Updated Content", mockComment.getContent());
        verify(commentRepository, times(1)).save(mockComment);
    }

    @Test
    void updateComment_Unauthorized_ShouldThrowAccessDeniedException() {
        UUID foreignEditorId = UUID.randomUUID();
        CommentChangeRequestDto dto = new CommentChangeRequestDto();
        dto.setCommentId(commentId);

        when(commentRepository.findById(commentId)).thenReturn(Optional.of(mockComment));

        assertThrows(AccessDeniedException.class, () -> commentService.updateComment(foreignEditorId, dto));
    }

    @Test
    void getCommentsForEpisode_Success_ShouldReturnPaginatedComments() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Comment> commentPage = new PageImpl<>(List.of(mockComment), pageable, 1);

        when(animeClient.episodeExists(episodeId)).thenReturn(true);
        when(commentRepository.findByEpisodeId(eq(episodeId), any(Pageable.class))).thenReturn(commentPage);

        CommentsForEpisodeResponseDto response = commentService.getCommentsForEpisode(episodeId, pageable);

        assertNotNull(response);
        assertNotNull(response.getComments());
        assertEquals(1, response.getComments().size());
        verify(commentRepository, times(1)).findByEpisodeId(episodeId, pageable);
    }

    @Test
    void getCommentsForEpisode_EpisodeNotFound_ShouldThrowException() {
        Pageable pageable = PageRequest.of(0, 10);
        when(animeClient.episodeExists(episodeId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> commentService.getCommentsForEpisode(episodeId, pageable));
    }

    @Test
    void getById_ShouldReturnOptionalComment() {
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(mockComment));

        Optional<Comment> result = commentService.getById(commentId);

        assertTrue(result.isPresent());
        assertEquals(commentId, result.get().getId());
    }

    @Test
    void findAll_ShouldReturnPageOfComments() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Comment> page = new PageImpl<>(List.of(mockComment));
        when(commentRepository.findAll(pageable)).thenReturn(page);

        Page<Comment> result = commentService.findAll(pageable);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void findFilteredComments_ShouldInvokeRepositoryWithSpecification() {
        CommentFilterRequestDTO dto = new CommentFilterRequestDTO();
        dto.setCommentId(Optional.of(commentId));
        dto.setContent(Optional.of("Content"));

        when(commentRepository.findAll(any(Specification.class))).thenReturn(List.of(mockComment));

        List<Comment> result = commentService.findFilteredComments(dto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(commentRepository, times(1)).findAll(any(Specification.class));
    }
}
