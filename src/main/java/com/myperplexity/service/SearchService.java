package com.myperplexity.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 실시간 웹 검색(RAG)과 로컬 LLM(Ollama)을 연결해 답변을 생성하는 서비스 클래스
 */
@Service
public class SearchService {

    // LangChain4j가 런타임에 SearchAssistant 인터페이스의 구현체(프록시)를 자동으로 생성해 담아둘 필드
    private final SearchAssistant assistant;

    /**
     * 생성자 주입: PerplexityConfig에 @Bean으로 등록해 둔 객체들을 Spring이 자동으로 넣어줌
     *
     * @param chatLanguageModel 로컬 Ollama 모델 (gemma4:12b)
     * @param webSearchRetriever Tavily 웹 검색 엔진을 감싼 Retriever
     */
    public SearchService(ChatLanguageModel chatLanguageModel,
                         ContentRetriever webSearchRetriever) {

        // AiServices 빌더로 인터페이스(SearchAssistant) + LLM + 웹 검색 Retriever를 하나로 묶어 조립
        // 이제 assistant.search(query)를 호출하면:
        // 1) Tavily로 웹 검색 수행 -> 2) 검색 결과를 프롬프트에 자동 주입 -> 3) Ollama에 전달해 답변 생성
        this.assistant = AiServices.builder(SearchAssistant.class)
                .chatLanguageModel(chatLanguageModel) // 추론에 사용할 LLM 연결
                .contentRetriever(webSearchRetriever) // 추론에 사용할 LLM 연결
                .build();
    }

    /**
     * 컨트롤러에서 넘어온 사용자 질문을 AI 비서에게 전달하고 최종 답변을 반환
     *
     * @param query 사용자가 입력한 검색어
     * @return 출처 번호와 URL이 포함된 LLM 답변 문자열
     */
    public String ask(String query) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일"));
        String enhancedQuery = today + " " + query;

        return assistant.search(enhancedQuery, today);
    }
}
