package ma.mm.automatisation_processus_achat.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

import java.util.List;
@Service
public class AiAgent {

    private final ChatClient chatClient;
    private final SimpleVectorStore vectorStore;

    public AiAgent(ChatClient.Builder builder,
                   ChatMemory chatMemory,
                   SimpleVectorStore vectorStore, SimpleVectorStore vectorStore1) {
        this.vectorStore = vectorStore1;

        this.chatClient = builder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new SimpleLoggerAdvisor(),
                        QuestionAnswerAdvisor.builder(vectorStore).build()
                )
                .build();
    }

    // ===============================
    //  Extraction CPS
    // ===============================
    public Flux<String> extractCPS(String question, String docId) {

        String systemPrompt = """
Tu es un expert en analyse des CPS (Cahier des Prescriptions Spéciales).

Ta mission :

1. Identifier TOUS les spécifications techniques les postes demandés dans le CPS.
2. Retourner uniquement un JSON valide.

FORMAT OBLIGATOIRE :

{
  "reference": "...",
  "postes": [
    "poste 1",
    "poste 2"
  ]
}

RÈGLES :
- N'invente rien.
- Si aucun poste trouvé → "postes": []
- Ne mets aucun texte hors JSON.
""";


        Prompt prompt = new Prompt(List.of(
                new SystemMessage(systemPrompt),
                new UserMessage(question)
        ));

        return chatClient
                .prompt(prompt)
                .advisors(a -> a.param(
                        "filterExpression",
                        "type == 'CPS' && docId == '" + docId + "'"
                ))
                .stream()
                .content();
    }

    // ===============================
    //  Extraction OFFRE
    // ===============================
    public Flux<String> extractOFFRE(String question,
                                     String docId,
                                     String supplierId) {

        String systemPrompt = """
Tu es un expert en analyse technique des marchés publics.

Tu dois analyser une OFFRE fournisseur par rapport aux postes demandés dans le CPS.

MISSION :

1) Vérifier si l'offre respecte TOUS les postes demandés dans le CPS.
2) Si elle respecte → extraire les spécifications techniques proposées.
3) Si elle ne respecte pas → ne pas faire d’extraction.

RÈGLES STRICTES :

- Réponds uniquement en JSON valide.
- Aucun texte explicatif.
- N’utilise pas ```json.
- N’invente aucune information.

Format obligatoire :

Si NON conforme :

{
  "type": "OFFRE",
  "conforme": false,
  "specifications_techniques": []
}

Si conforme :

{
  "type": "OFFRE",
  "conforme": true,
  "specifications_techniques": [
    "specification 1",
    "specification 2"
  ]
}
""";

        Prompt prompt = new Prompt(List.of(
                        new SystemMessage(systemPrompt),
                        new UserMessage(question)
                ));

                return chatClient
                        .prompt(prompt)
                        .advisors(a -> a.param(
                                "filterExpression",
                                "type == 'OFFRE' && docId == '" + docId + "' && supplierId == '" + supplierId + "'"
                        ))
                        .stream()
                        .content();
            }

    public Flux<String> verifyAndExtractOffre(String reference, String supplierId) {

        String prompt = """
    Tu es un expert en analyse des marchés publics.

    CONTEXTE :
    - CPS référence: %s
    - Offre fournisseur ID: %s

    ÉTAPE 1 :
    Vérifie si l'offre respecte les postes demandés dans le CPS.

    ÉTAPE 2 :
    Si l'offre est conforme,
    extrait la description technique fournie par le fournisseur pour chaque poste.

    RÈGLES IMPORTANTES :
    - Si NON conforme → retourne uniquement :

    {
      "conforme": false,
      "raison": "explication"
    }

    - Si conforme → retourne STRICTEMENT :

    {
      "conforme": true,
      "details": [
        {
          "poste": "...",
          "description_technique": "..."
        }
      ]
    }

    Ne retourne aucun texte hors JSON.
    """.formatted(reference, supplierId);

        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }
            public Flux<String> onQuery(String query) {
                return chatClient.prompt()
                        .user(query)
                        .stream()
                        .content();
            }


        }
