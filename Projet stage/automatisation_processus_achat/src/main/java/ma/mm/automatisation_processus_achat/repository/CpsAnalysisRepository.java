package ma.mm.automatisation_processus_achat.repository;

import ma.mm.automatisation_processus_achat.entites.CpsAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CpsAnalysisRepository extends JpaRepository<CpsAnalysis, Long> {
    List<CpsAnalysis> findByDocIdOrderByAnalysisDateDesc(String docId);
}
