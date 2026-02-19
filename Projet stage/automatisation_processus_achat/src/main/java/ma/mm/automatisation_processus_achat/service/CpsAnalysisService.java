package ma.mm.automatisation_processus_achat.service;

import ma.mm.automatisation_processus_achat.dtos.StoreResultRequest;
import ma.mm.automatisation_processus_achat.entites.CpsAnalysis;
import ma.mm.automatisation_processus_achat.enums.Statuts;
import ma.mm.automatisation_processus_achat.repository.CpsAnalysisRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class CpsAnalysisService {

    private final CpsAnalysisRepository repo;


    public CpsAnalysisService(CpsAnalysisRepository repo) {
        this.repo = repo;

    }
    public CpsAnalysis save(StoreResultRequest req) {
        CpsAnalysis analysis = new CpsAnalysis();
        analysis.setDocId(req.getDocId());
        analysis.setQuestion(req.getQuestion());
        analysis.setAgentResponse(req.getAgentResponse());
        analysis.setReference(req.getReference());
        analysis.setAnalysisDate(LocalDateTime.now());


        return repo.save(analysis);
    }

}
