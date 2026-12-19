package com.myperplexity.controller;

import com.myperplexity.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 클라이언트(브라우저/index.html)의 검색 요청을 받아 SearchService로 넘기는 컨트롤러
 */
@RestController
@RequestMapping("/api")
public class SearchController {
    private final SearchService searchService;


    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * GET /api/search?q=검색어 형태로 요청이 들어오면 실행
     * 결과를 JSON({ "query": "...", "answer": "..." }) 형태로 반환
     */
    @GetMapping("/search")
    public Map<String, String> search(@RequestParam String q) {
        String answer = searchService.ask(q);
        return Map.of("query", q, "answer", answer);
    }
}
