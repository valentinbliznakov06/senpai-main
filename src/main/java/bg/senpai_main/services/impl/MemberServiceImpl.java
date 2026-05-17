package bg.senpai_main.services.impl;

import bg.senpai_main.configs.RedisValue;
import bg.senpai_main.entities.Member;
import bg.senpai_main.exceptions.EntityAlreadyExistException;
import bg.senpai_main.repositories.MemberRepository;
import bg.senpai_main.services.MemberService;
import com.valka.notification.avro.UserUpdatedEvent;
import com.valka.notification.avro.UserUploadPfPEvent;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.valka.notification.avro.UserRegisteredEvent;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberServiceImpl implements MemberService {
    private final MemberRepository memberRepository;

    @Override
    public Member createMember(UserRegisteredEvent event) {
        if(memberRepository.existsByUsername(event.getUsername())){
            throw new EntityAlreadyExistException("Member already exists");
        }

        Member member = Member.builder()
                .username(event.getUsername())
                .id(UUID.fromString(event.getUserId()))
                .build();

        return memberRepository.save(member);
    }

    @Override
    @CacheEvict(value = RedisValue.Values.MEMBER_BY_ID, key = "#event.userId")
    public Member setPfp(UserUploadPfPEvent event) {
        Member member = memberRepository.findById(UUID.fromString(event.getUserId()))
                .orElseThrow(() -> new EntityNotFoundException("Member not found"));

        member.setProfilePictureUrl(event.getProfilePictureUrl());

        return memberRepository.save(member);
    }

    @Override
    @CacheEvict(value = RedisValue.Values.MEMBER_BY_ID, key = "#event.userId")
    public Member updateMember(UserUpdatedEvent event) {
        Member member = memberRepository.findById(UUID.fromString(event.getUserId()))
                .orElseThrow(() -> new EntityNotFoundException("Member not found with ID: " + event.getUserId()));

        if (event.getUsername() != null) {
            member.setUsername(event.getUsername());
        }

        if (event.getProfilePictureUrl() != null) {
            member.setProfilePictureUrl(event.getProfilePictureUrl());
        }

        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    @Override
    @Cacheable(value = RedisValue.Values.MEMBER_BY_ID, key = "#memberId")
    public Member findById(UUID memberId){
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member not found"));
    }

    @Transactional(readOnly = true)
    @Override
    public boolean existsById(UUID memberId) {
        return memberRepository.existsById(memberId);
    }
}
