package com.myperplexity.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.WebSearchContentRetriever;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * AI 모델(Ollama)과 웹 검색 엔진(Tavily)을 Spring Bean으로 등록하는 설정 클래스
 */
@Configuration
public class PerplexityConfig {

    //ollama.base-url 값을 주입
    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    //ollama.model-name 값을 주입
    @Value("${ollama.model-name}")
    private String ollamaModelName;

    //tavily.api-key 값을 주입
    @Value("${tavily.api-key}")
    private String tavilyApiKey;

    /**
     * 로컬 Ollama 서버와 통신하는 LLM 모델 Bean 등록
     */

    @Bean
    public ChatLanguageModel ChatModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(ollamaModelName)
                .temperature(0.1) // 검색 기반 답변이므로 낮게 설정해 사실 위주로 출력
                .numPredict(512) // 답변 길이 제한
                .timeout(Duration.ofSeconds(120))
                .build();
    }

    /**
     * 사용자 질문으로 실시간 웹 검색을 수행하고 관련 결과를 가져오는 Retriever Bean 등록
     */
    @Bean
    public ContentRetriever webSearchRetriever() {
        // Tavily 웹 검색 엔진 설정
        TavilyWebSearchEngine tavily = TavilyWebSearchEngine.builder()
                .apiKey(tavilyApiKey)
                .searchDepth("basic") // 검색 깊이 ("basic": 빠르고 API 크레딧 절약)
                .includeRawContent(false) // 검색 깊이 ("basic": 빠르고 API 크레딧 절약)
                .build();
        // LangChain4j의 RAG 파이프라인에 연결할 수 있도록 ContentRetriever로 래핑
        return WebSearchContentRetriever.builder()
                .webSearchEngine(tavily)                // 위에서 만든 Tavily 엔진 연결
                .maxResults(3)                          // 질문당 LLM에게 참고자료로 넘길 최대 검색 결과 개수
                .build();
    }
}
