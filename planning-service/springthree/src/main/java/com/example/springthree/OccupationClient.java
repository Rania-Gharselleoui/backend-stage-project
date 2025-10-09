package com.example.springthree;

import com.example.springthree.DTO.OccupationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@FeignClient
        (
        name = "occupation-service",
        url = "${ms2.url}"
)

public interface OccupationClient {
    @GetMapping("/api/occupations/search/byDateRange")
    List<OccupationDTO> getOccupationsByDateRange(
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam("dateFin")   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin
    );
    // 🔹 Nouveau endpoint : fetch occupations par liste d'IDs
    @GetMapping("/api/occupations/search/byIds")
    List<OccupationDTO> getOccupationsByIds(@RequestParam("ids") List<Long> ids);
}

