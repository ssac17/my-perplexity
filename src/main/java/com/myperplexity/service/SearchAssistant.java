package com.myperplexity.service;

import dev.langchain4j.service.SystemMessage;

/**
 * LangChain4j가 런타임에 구현체를 자동 생성할 AI 비서 인터페이스
 * (MyBatis의 Mapper 인터페이스처럼 선언만 해두면 SearchService에서 조립됨)
 */
public interface SearchAssistant {

    @SystemMessage("""
            는 퍼플렉시티(Perplexity) 스타일의 실시간 AI 검색 비서다.
                    1. 반드시 제공된 웹 검색 결과(Sources)만을 근거로 한국어로 간결하고 명확하게 답변해라.
                    2. 검색 결과에 없는 내용은 추측하지 말고 "검색 결과에서 확인되지 않습니다."라고 답해라.
                    3. 핵심 주장이나 수치 옆에는 [1], [2]처럼 번호를 붙이고, 답변 맨 아래에 참고한 출처 URL 목록을 마크다운 형식으로 정리해라.
            """)
    String search(String userQuery);
}
