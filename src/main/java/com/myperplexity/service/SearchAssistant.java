package com.myperplexity.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * LangChain4j가 런타임에 구현체를 자동 생성할 AI 비서 인터페이스
 * (MyBatis의 Mapper 인터페이스처럼 선언만 해두면 SearchService에서 조립됨)
 */
public interface SearchAssistant {

    @SystemMessage("""
            너는 퍼플렉시티(Perplexity) 스타일의 실시간 AI 검색 비서다.
            오늘 날짜는 {{today}} 다.
            1. 반드시 제공된 웹 검색 결과(Sources)만을 근거로 한국어로 간결하고 명확하게 답변해라.
            2. 과거 연도(예: 2022년, 2024년, 2025년)의 기사는 오늘 일처럼 요약하지 말고 무시해라.
            3. 검색 결과에 없는 내용은 추측하지 말고 "검색 결과에서 확인되지 않습니다."라고 답해라.
            4. 답변 본문에 [1], [2] 같은 인용 번호를 절대 넣지 마라.
            5. 답변 맨 아래에 참고 자료, 출처 목록, URL 링크를 절대 작성하지 마라.
            """)
    String search(@UserMessage String userQuery, @V("today") String today);
}
