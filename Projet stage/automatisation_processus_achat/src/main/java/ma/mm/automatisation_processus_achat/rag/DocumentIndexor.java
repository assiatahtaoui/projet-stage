package ma.mm.automatisation_processus_achat.rag;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class DocumentIndexor {

    private final SimpleVectorStore vectorStore;

    public DocumentIndexor(SimpleVectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void indexCps(MultipartFile pdf, String docId) throws IOException {
        index(pdf, docId, null, "CPS");
    }

    public void indexOffre(MultipartFile pdf, String docId, String supplierId) throws IOException {
        index(pdf, docId, supplierId, "OFFRE");
    }

    private void index(MultipartFile pdf, String docId, String supplierId, String type) throws IOException {
        Path dir = Path.of("data");
        Files.createDirectories(dir);
        File storeFile = dir.resolve("store.json").toFile();

        if (storeFile.exists()) vectorStore.load(storeFile);

        PagePdfDocumentReader reader = new PagePdfDocumentReader(pdf.getResource());
        List<Document> docs = reader.get();

        TextSplitter splitter = new TokenTextSplitter();
        List<Document> chunks = splitter.apply(docs);

        for (Document d : chunks) {
            d.getMetadata().put("type", type);
            d.getMetadata().put("docId", docId);
            if (supplierId != null) d.getMetadata().put("supplierId", supplierId);
            d.getMetadata().put("source", pdf.getOriginalFilename());
        }

        vectorStore.add(chunks);
        vectorStore.save(storeFile);
    }
}


