package bg.senpai_main.services;

import bg.senpai_main.configs.MemberData;
import bg.senpai_main.dtos.adminDtos.AdminMemberUpdateDto;
import bg.senpai_main.dtos.memberDtos.*;
import bg.senpai_main.entities.Member;
import bg.senpai_main.enums.Role;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberService {

    Optional<Member> findById(UUID id);

    Member createSnapshot(MemberCreateDTO dto);

    Member updateSnapshot(UUID id, MemberUpdateDTO dto);

    boolean existsById(UUID memberId);
}
