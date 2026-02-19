package ma.mm.automatisation_processus_achat.dtos;

import ch.qos.logback.core.status.Status;
import lombok.Data;



@Data
public class StoreResultRequest {
    private String docId;
    private String question;
    private String reference;
    private String agentResponse;
    private String sourceType;
    private String supplierId;

    public String getAgentResponse() {
        return agentResponse;
    }

    public String getDocId() {
        return docId;
    }

    public String getQuestion() {
        return question;
    }

    public String getReference() {
        return reference;
    }

    public void setAgentResponse(String agentResponse) {
        this.agentResponse = agentResponse;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }
}
