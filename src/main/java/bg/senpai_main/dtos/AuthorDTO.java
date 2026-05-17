package bg.senpai_main.dtos;

import bg.senpai_main.entities.Member;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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
