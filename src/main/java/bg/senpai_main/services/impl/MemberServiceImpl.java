package bg.senpai_main.services.impl;

import bg.senpai_main.dtos.memberDtos.MemberCreateDTO;
import bg.senpai_main.dtos.memberDtos.MemberUpdateDTO;
import bg.senpai_main.entities.Member;
import bg.senpai_main.exceptions.EntityAlreadyExistException;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.MemberRepository;
import bg.senpai_main.services.MemberService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;


    @Transactional(readOnly = true)
    @Override
    public Optional<Member> findById(UUID id) {
        return memberRepository.findById(id);
    }

    @Override
    public Member createSnapshot(MemberCreateDTO dto) {
        if (memberRepository.existsById(dto.getMemberId())) {
            throw new EntityAlreadyExistException("Member snapshot already exists with ID: " + dto.getMemberId());
        }

        Member member = Member.builder()
                .id(dto.getMemberId())
                .username(dto.getUsername())
                .profilePictureUrl(dto.getProfilePicture())
                .build();

        return memberRepository.save(member);
    }

    @Override
    public Member updateSnapshot(UUID id, MemberUpdateDTO dto) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Member snapshot not found with ID: " + id));

        dto.getUsername().ifPresent(member::setUsername);
        dto.getProfilePicture().ifPresent(member::setProfilePictureUrl);


        return memberRepository.save(member);
    }

    @Override
    public boolean existsById(UUID memberId) {
        return memberRepository.existsById(memberId);
    }
}
