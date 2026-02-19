package ma.mm.automatisation_processus_achat.controller;

import ma.mm.automatisation_processus_achat.agents.AiAgent;
import ma.mm.automatisation_processus_achat.dtos.StoreResultRequest;
import ma.mm.automatisation_processus_achat.entites.CpsAnalysis;
import ma.mm.automatisation_processus_achat.rag.DocumentIndexor;
import ma.mm.automatisation_processus_achat.service.CpsAnalysisService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.Map;

@CrossOrigin("*")
@RestController
@RequestMapping("/api")
public class AgentController {

    private final AiAgent aiAgent;
    private final DocumentIndexor indexor;
    private final CpsAnalysisService cpsAnalysisService;

    public AgentController(AiAgent aiAgent, DocumentIndexor indexor, CpsAnalysisService cpsAnalysisService) {
        this.aiAgent = aiAgent;
        this.indexor = indexor;
        this.cpsAnalysisService = cpsAnalysisService;
    }

    // 1) Upload + Index CPS
    @PostMapping(value = "/upload/cps", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> uploadCps(
            @RequestPart("file") MultipartFile file,
            @RequestParam String docId
    ) throws IOException {

        indexor.indexCps(file, docId);

        return Map.of(
                "status", "CPS_INDEXED",
                "docId", docId,
                "file", file.getOriginalFilename()
        );
    }

    // 2) Upload + Index Offre Fournisseur
    @PostMapping(value = "/upload/offre", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> uploadOffre(
            @RequestPart("file") MultipartFile file,
            @RequestParam String docId,
            @RequestParam String supplierId
    ) throws IOException {

        indexor.indexOffre(file, docId, supplierId);

        return Map.of(
                "status", "OFFRE_INDEXED",
                "docId", docId,
                "supplierId", supplierId,
                "file", file.getOriginalFilename()
        );
    }

    @PostMapping("/verifyOffre")
    public Flux<String> verify(
            @RequestParam String reference,
            @RequestParam String supplierId) {

        return aiAgent.verifyAndExtractOffre(reference, supplierId);
    }


    @GetMapping(value = "/askAgent", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> askAgent(@RequestParam(defaultValue = "Hello") String query) {
        return aiAgent.onQuery(query);
    }

    @PostMapping(value = "/extractAndStore", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> extractAndStore(@RequestBody StoreResultRequest req) {

        if (req.getSourceType() == null || req.getSourceType().isBlank()) {
            return Mono.just(Map.of("error", "sourceType is required: CPS or OFFRE"));
        }
        if (req.getDocId() == null || req.getDocId().isBlank()) {
            return Mono.just(Map.of("error", "docId is required"));
        }
        if (req.getQuestion() == null || req.getQuestion().isBlank()) {
            return Mono.just(Map.of("error", "question is required"));
        }

        Flux<String> stream;

        if ("CPS".equalsIgnoreCase(req.getSourceType())) {
            stream = aiAgent.extractCPS(req.getQuestion(), req.getDocId());
        } else if ("OFFRE".equalsIgnoreCase(req.getSourceType())) {
            if (req.getSupplierId() == null || req.getSupplierId().isBlank()) {
                return Mono.just(Map.of("error", "supplierId is required when sourceType=OFFRE"));
            }
            stream = aiAgent.extractOFFRE(req.getQuestion(), req.getDocId(), req.getSupplierId());
        } else {
            return Mono.just(Map.of("error", "sourceType must be CPS or OFFRE"));
        }

        return stream
                .collectList()
                .map(list -> String.join("", list))
                .map(response -> {
                    req.setAgentResponse(response);

                    CpsAnalysis saved = cpsAnalysisService.save(req);

                    return Map.of(
                            "status", "STORED",
                            "id", saved.getId(),
                            "docId", saved.getDocId(),
                            "reference", saved.getReference(),
                            "sourceType", req.getSourceType(),
                            "supplierId", req.getSupplierId() == null ? "" : req.getSupplierId(),
                            "result", response
                    );
                });
    }


}
