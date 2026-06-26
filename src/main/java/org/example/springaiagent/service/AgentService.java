package org.example.springaiagent.service;

import org.example.springaiagent.tool.CurrencyTools;
import org.example.springaiagent.tool.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private final ChatClient chatClient;


    /**
     * 생성자에서 ChatClient를 한 번만 빌드.
     * - ChatClient.Builder: spring-ai-starter-model-openai 가 자동 등록해 주는 빌더(주입받음)
     * - defaultSystem(): 시스템 프롬프트(역할/말투/언어 지시)
     * - defaultTools(): @Tool 메서드를 가진 객체들을 등록 → LLM이 필요 시 자동 호출
     */
    public AgentService(ChatClient.Builder builder, WeatherTools weatherTools, CurrencyTools currencyTools) {
        this.chatClient = builder
                .defaultSystem("너는 날씨와 환율을 알려주는 도우미다. "
                        + "필요하면 제공된 도구를 사용하고, 답변은 한국어로 자연스럽게 작성해라.")
                .defaultTools(weatherTools, currencyTools)
                .build();
    }


    /**
     * 사용자 메시지를 LLM에 전달하고 최종 답변(문자열)을 반환.
     * 내부적으로 모델이 도구 호출이 필요하다고 판단하면 Spring AI가 도구를 실행하고
     * 그 결과를 다시 모델에 넣는 과정을 반복(도구 호출 루프)한 뒤 최종 답을 만든다.
     */
    public String ask(String message) {
        return chatClient.prompt()  // 새 프롬프트 시작
                .user(message)  // 사용자 메시지 설정
                .call()     // 모델 호출
                .content();     // 최종 텍스트 응답 추출
    }
}
