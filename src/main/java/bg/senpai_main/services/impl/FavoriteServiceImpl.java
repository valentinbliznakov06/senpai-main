package bg.senpai_main.services.impl;

import bg.senpai_main.clients.AnimeClient;
import bg.senpai_main.dtos.favoriteDtos.FavoriteAddRequestDto;
import bg.senpai_main.entities.Favorite;
import bg.senpai_main.entities.Member;
import bg.senpai_main.exceptions.EntityAlreadyExistException;
import bg.senpai_main.exceptions.EntityNotFoundException;
import bg.senpai_main.repositories.FavoriteRepository;
import bg.senpai_main.services.FavoriteService;
import bg.senpai_main.services.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final MemberService memberService;
    private final AnimeClient animeClient;

    @Override
    public Favorite addToFavorites(UUID memberId,
                                   FavoriteAddRequestDto dto) {


        if (!Boolean.TRUE.equals(animeClient.animeExists(dto.getAnimeId()))) {
            throw new EntityNotFoundException("Anime not found");
        }

        Member member = memberService.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member not found"));

        if (favoriteRepository.existsByMemberAndAnimeId(member, dto.getAnimeId())) {
            throw new EntityAlreadyExistException("Anime already in favorites!");
        }

        Favorite favorite = Favorite.builder()
                .member(member)
                .animeId(dto.getAnimeId())
                .hiAnimeId(dto.getHiAnimeId())
                .build();

        return favoriteRepository.save(favorite);
    }

    @Override
    public void removeFavourite(UUID memberId, UUID favouriteId) {
        Favorite favorite = favoriteRepository.findById(favouriteId)
                .orElseThrow(() -> new EntityNotFoundException("Favourite not found"));

        if(favorite.getMember().getId().compareTo(memberId) != 0){
            throw new RuntimeException("Unauthorized delete");
        }

        favoriteRepository.delete(favorite);
    }


    @Override
    public Page<Favorite> getFavoritesAnimesByMember(UUID memberId, Pageable pageable) {
        if(memberService.existsById(memberId)){
            throw new EntityNotFoundException("Member not found!");
        }

        return favoriteRepository.findByMember_Id(memberId, pageable);
    }

    @Override
    public Optional<Favorite> findById(UUID id) {
        return favoriteRepository.findById(id);
    }
}
