package org.example.springaiagent.controller;

import org.example.springaiagent.service.AgentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AgentController {

    private final AgentService agentService;


    /**
     * 채팅 엔드포인트.
     * POST /chat 본문: { "message": "서울 날씨 알려줘" }
     * 응답:           { "reply":   "서울 현재 날씨: ..." }
     *
     * @RequestBody : JSON 본문을 ChatRequest 레코드로 역직렬화
     */
    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }


    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return new ChatResponse(agentService.ask(request.message()));
    }

    // 요청 본문 DTO
    public record ChatRequest(String message) {
    }

    // 응답 본문 DTO
    public record ChatResponse(String reply) {
    }
}
