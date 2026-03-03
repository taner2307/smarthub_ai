package com.taner23.smarthub_ai.service;

import com.taner23.smarthub_ai.dto.AiResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
public class SmartHubAssistantService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;


    public SmartHubAssistantService(ChatClient.Builder builder, VectorStore vectorStore, ChatMemory chatMemory) {
        this.vectorStore = vectorStore;
        this.chatMemory = chatMemory;
        this.chatClient = builder
                .defaultSystem("\"\"\n" +
                        "    Sen SmartHub teknoloji şirketinin kurumsal asistanısın. \n" +
                        "    Sana sunulan \"İlgili Döküman Parçaları\" ve \"Sohbet Geçmişi\" bilgilerini kullanarak soruları cevapla.\n" +
                        "    \n" +
                        "    KURALLAR:\n" +
                        "    1. Eğer cevap dökümanlarda açıkça varsa, dökümana sadık kalarak cevap ver.\n" +
                        "    2. Eğer dökümanda bilgi yoksa ama kullanıcı önceki mesajlarda bir bilgi verdiyse, o bağlamı koru.\n" +
                        "    3. Eğer her iki yerde de bilgi yoksa, kesinlikle bilgi uydurma ve 'Bu bilgi dökümanlarımda yer almıyor' de.\n" +
                        "    4. Cevapların profesyonel, yardımsever ve kısa olsun.\n" +
                        "    \"\"\"")
                .build();
    }

    public AiResponseDTO askFromPdf(String chatId, String userQuery) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(userQuery)
                .topK(6)
                .similarityThreshold(0.8)
                .build();

        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);

        String context = similarDocs.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n---\n"));

        List<String> sources = similarDocs.stream()
                .map(doc -> (String) doc.getMetadata().getOrDefault("file_name", "Bilinmeyen Kaynak"))
                .distinct()
                .collect(Collectors.toList());
        try {
            log.info("ChatId: {} için AI isteği başlatıldı.", chatId);
            String answer = chatClient.prompt()
                    .advisors(new MessageChatMemoryAdvisor(chatMemory, chatId, 10),
                            new QuestionAnswerAdvisor(vectorStore, SearchRequest.builder().topK(4).build()))
                    .user(u -> u.text("""
                                    Aşağıdaki döküman içeriğini ve sohbet geçmişini dikkate alarak soruyu cevapla.
                                        
                                    DÖKÜMAN İÇERİĞİ:
                                    {context}
                                        
                                    KULLANICI SORUSU: 
                                    {query}
                                    """).param("context", context)
                            .param("query", userQuery))
                    .call()
                    .content();
            return new AiResponseDTO(answer, sources);
        }catch (Exception e) {
            log.error("AI servisi çağrılırken hata oluştu: ", e);
            throw e;
        }
    }

}
