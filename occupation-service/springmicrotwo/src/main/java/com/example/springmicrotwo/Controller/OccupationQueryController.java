package com.example.springmicrotwo.Controller;

import com.example.springmicrotwo.DTO.OccupationDTO;
import com.example.springmicrotwo.Service.OccupationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/occupations/search")
public class OccupationQueryController {

    private final OccupationService occupationService;

    @Autowired
    public OccupationQueryController(OccupationService occupationService) {
        this.occupationService = occupationService;
    }

    @GetMapping("/byDateRange")
    public List<OccupationDTO> getOccupationsByDateRange(
            @RequestParam("dateDebut")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,

            @RequestParam("dateFin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {

        return occupationService.findByDateRange(dateDebut, dateFin);
    }
    @GetMapping("/byIds")
    public ResponseEntity<List<OccupationDTO>> getOccupationsByIds(@RequestParam List<Long> ids) {
        List<OccupationDTO> occupations = occupationService.findByIds(ids);
        return ResponseEntity.ok(occupations);
    }

}
