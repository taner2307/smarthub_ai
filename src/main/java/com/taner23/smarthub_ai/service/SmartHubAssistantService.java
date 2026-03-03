package com.taner23.smarthub_ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SmartHubAssistantService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public SmartHubAssistantService(ChatClient.Builder builder, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory()))
                .defaultSystem("Sen bir kurumsal asistansın. SADECE sana sunulan döküman içeriğine göre cevap ver. " +
                        "Eğer dökümanda bilgi yoksa 'Bu bilgi dökümanlarımda yer almıyor' de.")
                .build();
    }

    public String askFromPdf(String chatId, String userQuery) {
        // 1. PDF içeriklerinden en alakalı 4 tanesini getir
        List<Document> similarDocs = vectorStore.similaritySearch(SearchRequest.query(userQuery).withTopK(4));

        // 2. Bulunan parçaları metin haline getir
        String context = similarDocs.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n---\n"));

        // 3. AI'ya 'Context' (Bağlam) olarak sun
        return chatClient.prompt()
                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY,chatId))
                .user(u -> u.text("Soru: {query}\n\nİlgili Döküman Parçaları:\n{context}")
                        .param("query", userQuery)
                        .param("context", context))
                .call()
                .content();
    }
}
