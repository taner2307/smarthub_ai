package com.taner23.smarthub_ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class KnowledgeService {

    private final VectorStore vectorStore;

    public void ingestPdf(Resource resource) {
        // 1. PDF'i oku
        TikaDocumentReader reader = new TikaDocumentReader(resource);

        // 2. Parçalara böl (Chunking)
        // 800 karakterlik bloklar yapıyoruz, 100 karakter birbiriyle çakışsın ki anlam kopmasın
        TokenTextSplitter splitter = new TokenTextSplitter(800, 100, 5, 10000, true);
        List<Document> documents = reader.get();
        List<Document> splitDocuments = splitter.apply(documents);

        // 3. Vektör DB'ye (pgvector) kaydet
        log.info("PDF parçalanıyor: {} parça oluşturuldu.", splitDocuments.size());
        vectorStore.accept(splitDocuments);
    }

}
