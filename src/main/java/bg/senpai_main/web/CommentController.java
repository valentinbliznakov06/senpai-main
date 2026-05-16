package bg.senpai_main.web;

import bg.senpai_main.configs.MemberData;
import bg.senpai_main.dtos.AuthorDTO;
import bg.senpai_main.dtos.commentDtos.*;
import bg.senpai_main.entities.Comment;
import bg.senpai_main.responses.CommentsForEpisodeResponseDto;
import bg.senpai_main.services.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/comments")
public class CommentController {
    private final CommentService commentService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getCommentById(@PathVariable("id") UUID commentId){
        return ResponseEntity.ok(commentService.getById(commentId).orElseThrow(() -> new IllegalArgumentException("Comment not found")));
    }

    @GetMapping
    public ResponseEntity<CommentsForEpisodeResponseDto> getCommentsForEpisode(@AuthenticationPrincipal MemberData memberData,
                                                                             @RequestParam("episodeId") UUID episodeId,
                                                                             @RequestParam(defaultValue = "0") int page,
                                                                             @RequestParam(defaultValue = "15") int size){

        Page<Comment> comments = commentService.getCommentsForEpisode(episodeId, PageRequest.of(Math.max(0, page - 1), Math.max(1, size)));

        List<CommentsGetForEpisodeResponseDto> commentsGetForEpisodeResponseDtoList = comments.getContent()
                .stream()
                .map(comment -> CommentsGetForEpisodeResponseDto
                        .builder()
                        .content(comment.getContent())
                        .commentAuthor(AuthorDTO.from(comment.getMember()))
                        .id(comment.getId())
                        .createdOn(comment.getCreatedOn())
                        .episodeId(comment.getEpisodeId())
                        .build()
                ).toList();

        CommentsForEpisodeResponseDto commentsForEpisodeResponseDto = new CommentsForEpisodeResponseDto(
                comments,
                commentsGetForEpisodeResponseDtoList,
                memberData != null
        );

        return ResponseEntity.ok(commentsForEpisodeResponseDto);
    }

    @PostMapping
    public ResponseEntity<CommentAddResponseDto> addComment(@AuthenticationPrincipal MemberData memberData,
                                                            @RequestBody CommentAddRequestDto commentDto) {
        Comment comment = commentService.addComment(memberData.getUserId(), commentDto);

        CommentAddResponseDto commentAddResponseDto = CommentAddResponseDto.builder()
                .success(true)
                .statusCode(201)
                .content(comment.getContent())
                .commentId(comment.getId())
                .build();

        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(comment.getId())
                .toUri();

        return ResponseEntity.created(location).body(commentAddResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> removeComment(@AuthenticationPrincipal MemberData memberData, @PathVariable("id") UUID id){
        commentService.removeComment(memberData.getUserId(), id);
        return ResponseEntity.ok("Comment entry deleted");

    }

    @PatchMapping()
    public ResponseEntity<CommentChangeResponseDto> changeComment(@AuthenticationPrincipal MemberData memberData, @RequestBody CommentChangeRequestDto commentChangeRequestDto){
        Comment comment = commentService.updateComment(memberData.getUserId(), commentChangeRequestDto);

        CommentChangeResponseDto commentChangeResponseDto = CommentChangeResponseDto
                .builder()
                .newContent(comment.getContent())
                .commentId(comment.getId())
                .build();

        return ResponseEntity.ok(commentChangeResponseDto);
    }

}
