package bg.senpai_main.specification;

import bg.senpai_main.entities.Comment;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDateTime;
import java.util.UUID;

public class CommentSpecification {

    public static Specification<Comment> hasId(UUID commentId) {
        return (root, query, cb) ->
                commentId == null ? null : cb.equal(root.get("id"), commentId);
    }

    public static Specification<Comment> contentLike(String content) {
        return (root, query, cb) ->
                (content == null || content.isBlank()) ? null :
                        cb.like(cb.lower(root.get("content")), "%" + content.toLowerCase() + "%");
    }

    public static Specification<Comment> createdOn(LocalDateTime createdOn) {
        return (root, query, cb) ->
                createdOn == null ? null : cb.equal(root.get("createdOn"), createdOn);
    }

    public static Specification<Comment> updatedOn(LocalDateTime updateOn) {
        return (root, query, cb) ->
                updateOn == null ? null : cb.equal(root.get("updateOn"), updateOn);
    }

    public static Specification<Comment> hasMemberUsername(String username) {
        return (root, query, cb) ->
                (username == null || username.isBlank()) ? null :
                        cb.equal(root.get("member").get("username"), username);
    }

    public static Specification<Comment> hasEpisodeId(String episodeId) {
        return (root, query, cb) ->
                (episodeId == null || episodeId.isBlank()) ? null :
                        cb.equal(root.get("episode").get("id"), episodeId);
    }
}