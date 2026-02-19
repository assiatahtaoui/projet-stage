package ma.mm.automatisation_processus_achat.entites;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class Contrat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private char reference;
    @Lob
    private byte[] bordeaux;
    @Lob
    private byte[] letteDengagement;
}
