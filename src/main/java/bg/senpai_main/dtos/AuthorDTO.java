package bg.senpai_main.dtos;

import bg.senpai_main.entities.Member;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class AuthorDTO {
    private UUID id;
    private String username;
    private String profilePictureUrl;

    public static AuthorDTO from(Member member) {
        return AuthorDTO.builder()
                .id(member.getId())
                .username(member.getUsername())
                .profilePictureUrl(member.getProfilePictureUrl())
                .build();
    }
}
