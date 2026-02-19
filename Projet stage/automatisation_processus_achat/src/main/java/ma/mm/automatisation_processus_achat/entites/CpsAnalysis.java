package ma.mm.automatisation_processus_achat.entites;
import jakarta.persistence.*;
import lombok.Data;
import ma.mm.automatisation_processus_achat.enums.Statuts;


import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "cps_analysis")
public class CpsAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;


    @Column(name = "doc_id", nullable = false)
    private String docId;


    @Column(name = "reference_cps" , nullable = false)
    private String reference;


    @Column(columnDefinition = "text")
    private String question;


    @Column(name = "agent_response", columnDefinition = "text")
    private String agentResponse;


    @Enumerated(EnumType.STRING)
    @Column(name = "statuts")
    private Statuts statuts;


    @Column(name = "analysis_date")
    private LocalDateTime analysisDate = LocalDateTime.now();

    public void setDocId(String docId) { this.docId = docId; }
    public void setReference(String reference) { this.reference = reference; }
    public void setQuestion(String question) { this.question = question; }
    public void setAgentResponse(String agentResponse) { this.agentResponse = agentResponse; }
    public void setStatuts(Statuts statuts) { this.statuts = statuts; }
    public void setAnalysisDate(LocalDateTime analysisDate) { this.analysisDate = analysisDate; }

    public String getAgentResponse() {
        return agentResponse;
    }

    public LocalDateTime getAnalysisDate() {
        return analysisDate;
    }

    public String getDocId() {
        return docId;
    }

    public String getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getReference() {
        return reference;
    }

    public Statuts getStatuts() {
        return statuts;
    }
}
