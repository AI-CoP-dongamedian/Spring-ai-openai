package org.example.springaiagent.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * 날씨 조회 "도구(Tool)" 모음.
 *
 * @Component 로 빈 등록되어, AgentService 에서 defaultTools()로 ChatClient에 연결된다.
 * LLM이 사용자 질문을 보고 이 클래스의 @Tool 메서드를 스스로 호출한다.
 */
@Component
public class WeatherTools {

    // 외부 날씨 API 호출용 (AppConfig에서 등록한 빈을 주입)
    private final RestTemplate restTemplate;

    @Value("${app.weather-api-key}")
    private String apiKey;

    public WeatherTools(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 현재 날씨 조회 도구.
     *
     * @Tool 의 description 은 "이 도구가 무슨 일을 하는지"를 LLM에게 알려주는 설명이며,
     * LLM은 이 설명을 보고 날씨 질문일 때 이 메서드를 호출하기로 결정한다.
     * 반환한 문자열이 그대로 모델에게 전달되어 최종 답변 생성에 쓰인다.
     */
    @Tool(description = "특정 도시의 현재 날씨(기온, 날씨 상태)를 조회한다")
    public String getCurrentWeather(@ToolParam(description = "도시 이름 (영어). 예: Seoul, Tokyo, London") String city) {
        try {
            // OpenWeatherMap 현재 날씨 API URL 구성
            // units=metric → 섭씨, lang=kr → 날씨 설명을 한국어로
            String url = "https://api.openweathermap.org/data/2.5/weather"
                    + "?q=" + city
                    + "&appid=" + apiKey
                    + "&units=metric&lang=kr";

            // JSON 응답을 Map 으로 받음
            @SuppressWarnings("unchecked")
            Map<String, Object> body = restTemplate.getForObject(url, Map.class);

            // 응답 자체가 비어 있으면 안내 메시지 반환
            if (body == null) {
                return city + " 날씨 정보를 가져오지 못했습니다.";
            }

            // "main" 객체 안에 기온(temp)이 들어 있음
            @SuppressWarnings("unchecked")
            Map<String, Object> main = (Map<String, Object>) body.get("main");

            // "weather"는 배열, 첫 번째 요소의 description 이 날씨 상태(예: 맑음)
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> weather = (List<Map<String, Object>>) body.get("weather");

            Object temp = main != null ? main.get("temp") : null;

            String description = (weather != null && !weather.isEmpty())
                    ? String.valueOf(weather.getFirst().get("description"))
                    : "정보 없음";

            return String.format("%s 현재 날씨: %s, 기온 %s℃", city, description, temp);

        } catch (Exception e) {
            return city + " 날씨 정보를 가져오지 못했습니다: " + e.getMessage();
        }
    }
}
