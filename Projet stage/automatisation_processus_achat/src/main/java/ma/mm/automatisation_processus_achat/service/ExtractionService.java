package ma.mm.automatisation_processus_achat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.mm.automatisation_processus_achat.dto.ExtractionResultDTO;
import ma.mm.automatisation_processus_achat.entites.CpsAnalysis;
import ma.mm.automatisation_processus_achat.repository.CpsAnalysisRepository;
import org.springframework.stereotype.Service;

@Service
public class ExtractionService {

    private final ObjectMapper mapper;


    public ExtractionService(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public ExtractionResultDTO parse(String raw) {
        try {
            return mapper.readValue(cleanJson(raw), ExtractionResultDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Réponse AI invalide: JSON non parsable", e);
        }
    }

    private String cleanJson(String raw) {
        if (raw == null) return null;
        return raw.replaceAll("(?s)```json\\s*", "")
                .replaceAll("(?s)```\\s*", "")
                .trim();
    }
        }




