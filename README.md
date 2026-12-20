# My Perplexity

Tavily 웹 검색 결과를 바탕으로 로컬 Ollama 모델이 답변을 생성하는 실시간 웹 검색 기반 RAG 애플리케이션입니다. Spring Boot와 LangChain4j로 검색과 답변 생성을 연결하고, 브라우저에서 질문과 답변을 주고받을 수 있습니다.

## 1. 프로젝트 개요

사용자 질문을 Tavily로 검색한 뒤 검색 결과를 Ollama 모델에 전달해 한국어 답변을 생성합니다. 현재 날짜도 질문과 프롬프트에 포함해 답변에 최신성 맥락을 제공하며, 검색 결과에 없는 내용을 추측하지 않도록 프롬프트로 제어합니다.

## 2. 주요 기술 스택

| 기술 | 프로젝트 내 사용 |
|---|---|
| Java 21 | Gradle toolchain으로 지정 |
| Spring Boot 3.5.0 | 웹 애플리케이션 구성 |
| LangChain4j 1.0.0-beta1 | AI 서비스 및 RAG 파이프라인 구성 |
| Ollama | 로컬 채팅 모델 연동 |
| Tavily API | 웹 검색 결과 조회 |
| Gradle | 빌드 및 의존성 관리 |
| HTML, CSS, JavaScript | 검색 대화형 웹 화면 |

## 3. 동작 원리 / 아키텍처

```text
브라우저에서 질문 입력
    ↓ GET /api/search?q=...
SearchController
    ↓
SearchService
    ├─ 오늘 날짜를 질문 앞에 추가
    └─ SearchAssistant 호출
          ↓
       LangChain4j AiServices
          ├─ Retrieval: Tavily 웹 검색, 최대 3개 결과
          ├─ Augmented: 검색 결과를 모델 입력에 포함
          └─ Generation: Ollama 모델이 답변 생성
    ↓
JSON 응답 { "query": "...", "answer": "..." }
    ↓
브라우저에 답변 표시
```

`PerplexityConfig`가 Ollama `ChatLanguageModel`과 Tavily 기반 `ContentRetriever`를 Spring Bean으로 등록합니다. `SearchService`는 두 Bean을 LangChain4j `AiServices`에 연결해 검색과 답변 생성을 조립합니다.

## 4. 프로젝트 구조 및 주요 클래스

```text
src/main/java/com/myperplexity/
├── MyPerplexityApplication.java
├── config/
│   └── PerplexityConfig.java
├── controller/
│   └── SearchController.java
└── service/
    ├── SearchAssistant.java
    └── SearchService.java

src/main/resources/
├── application.properties
└── static/
    └── index.html

src/test/java/com/myperplexity/
└── MyPerplexityApplicationTests.java
```

- **`MyPerplexityApplication`**: Spring Boot 애플리케이션 시작점입니다.
- **`PerplexityConfig`**: Ollama 모델과 Tavily 웹 검색 retriever를 설정하고 Bean으로 등록합니다. 검색 깊이는 `basic`, 검색 결과 수는 최대 3개입니다.
- **`SearchController`**: `GET /api/search?q=질문` 요청을 받아 `query`와 `answer`를 JSON으로 반환합니다.
- **`SearchService`**: 현재 날짜를 `yyyy년 MM월 dd일` 형식으로 만들고 질문에 붙여 `SearchAssistant`를 호출합니다.
- **`SearchAssistant`**: LangChain4j가 구현체를 생성하는 AI 서비스 인터페이스입니다. 시스템 프롬프트에서 한국어 답변, 검색 결과 기반 응답, 오래된 기사 처리, 근거가 없는 내용의 응답 방식을 지정합니다.
- **`index.html`**: 질문 입력, 예시 질문, 로딩 표시 및 답변 출력을 담당하는 정적 웹 화면입니다.
- **`MyPerplexityApplicationTests`**: Spring 애플리케이션 컨텍스트 로딩 테스트를 포함합니다.

## 5. 트러블슈팅 및 개선 포인트

- **날짜 주입으로 최신성 맥락 제공**: `SearchService`가 현재 날짜를 질문 앞에 추가하고 `SearchAssistant`의 프롬프트 변수로도 전달합니다. 과거 연도의 기사를 오늘의 정보처럼 요약하지 않도록 지시하지만, 검색 단계에서 오래된 결과를 필터링하는 기능은 구현되어 있지 않습니다.
- **프롬프트로 답변 범위 제어**: 검색 결과만 근거로 한국어 답변을 작성하고, 결과에 없는 내용은 추측하지 않도록 했습니다. 답변 본문에 인용 번호나 출처 목록, URL을 포함하지 않도록 지시합니다.
- **모델 응답 설정**: 온도 `0.1`, 최대 생성 토큰 수 `512`, 타임아웃 `120초`로 설정되어 있습니다.
- **설정 파일 형식 확인**: 현재 저장소는 `application.yml`이 아니라 `application.properties`를 사용합니다. 실행 전 Ollama 주소와 모델명, Tavily API 키를 확인해야 합니다.

## 6. 로컬 실행 방법

### 사전 준비

- JDK 21
- Ollama 설치 및 실행
- Tavily API 키

`application.properties`의 기본 모델은 `gemma3:4b`입니다. Ollama에서 모델을 준비하고 서버를 실행합니다.

```bash
ollama pull gemma3:4b
ollama serve
```

### Tavily API 키 설정

Linux/macOS 셸에서 환경 변수를 설정합니다.

```bash
export TAVILY_API_KEY="발급받은_Tavily_API_키"
```

`src/main/resources/application.properties`에서 설정을 확인할 수 있습니다.

```properties
server.port=8080
ollama.base-url=http://localhost:11434
ollama.model-name=gemma3:4b
tavily.api-key=${TAVILY_API_KEY}
```

### 애플리케이션 실행

프로젝트 루트에서 실행합니다.

```bash
./gradlew bootRun
```

브라우저에서 `http://localhost:8080`에 접속하거나 API를 직접 호출합니다.

```bash
curl --get "http://localhost:8080/api/search" \
  --data-urlencode "q=최신 IT 뉴스 요약해줘"
```
