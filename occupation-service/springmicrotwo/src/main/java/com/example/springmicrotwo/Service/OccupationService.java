package com.example.springmicrotwo.Service;

import com.example.springmicrotwo.DTO.OccupationCreateRequest;
import com.example.springmicrotwo.DTO.OccupationDTO;
import com.example.springmicrotwo.DTO.OccupationResponse;
import com.example.springmicrotwo.entities.Occupation;

import java.time.LocalDateTime;
import java.util.List;

public interface OccupationService {
    OccupationResponse createOccupation(OccupationCreateRequest request);
    OccupationResponse mapToResponse(Occupation occupation);
    List<OccupationResponse> getAllOccupations();
    OccupationResponse getOccupationById(Long id);
    void deleteOccupation(Long id);




    List<OccupationDTO> findByDateRange(LocalDateTime dateDebut, LocalDateTime dateFin);
}
