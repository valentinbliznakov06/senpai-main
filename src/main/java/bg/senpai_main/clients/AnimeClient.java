package bg.senpai_main.clients;

import bg.senpai.common.dtos.*;
import bg.senpai_main.configs.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(
        name = "anime-service",
        url = "${anime.service.url:http://localhost:8081/api/v1}",
        configuration = FeignConfig.class
)
public interface AnimeClient {

    @GetMapping("/episode/{episodeId}/exists")
    Boolean episodeExists(@PathVariable UUID episodeId);

    @GetMapping("/anime/{animeId}/exists")
    Boolean animeExists(UUID animeId);

}

