package org.example.springaiagent.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 환율 조회/환산 "도구(Tool)" 모음.
 * open.er-api.com 을 사용하며 API 키가 필요 없다.
 */
@Component
public class CurrencyTools {

    private final RestTemplate restTemplate;

    public CurrencyTools(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


    /**
     * 환율 조회 + 금액 환산 도구.
     * 예: from=USD, to=KRW, amount=100 → 100달러를 원화로 환산한 결과 반환.
     */
    @Tool(description = "두 통화 간 환율을 조회하고 주어진 금액을 환산한다.")
    public String convertCurrency(
            @ToolParam(description = "기준 통화 코드 (ISO 4217). 예: USD, EUR, JPY") String from,
            @ToolParam(description = "대상 통화 코드 (ISO 4217), 예: KRW, USD") String to,
            @ToolParam(description = "환산할 금액, 예: 100") double amount) {
        try {
            // 기준 통화(from)에 대한 최신 환율 목록 조회 (키 불필요)
            String url = "https://open.er-api.com/v6/latest/" + from.toUpperCase();

            @SuppressWarnings("unchecked")
            Map<String, Object> body = restTemplate.getForObject(url, Map.class);

            // result 필드가 "success"가 아니면 실패로 간주
            if (body == null || !"success".equals(body.get("result"))) {
                return from + " 환율 정보를 가져오지 못했습니다.";
            }

            // "rates" 안에 통화코드별 환율이 들어 있음 (예: rates.KRW)
            @SuppressWarnings("unchecked")
            Map<String, Object> rates = (Map<String, Object>) body.get("rates");
            Object rateObj = rates != null ? rates.get(to.toUpperCase()) : null;

            // 대상 통화가 목록에 없으면 안내
            if (rateObj == null) {
                return to + " 통화에 대한 환율 정보가 없습니다.";
            }

            // 환율 추출 후 금액 환산
            double rate = ((Number) rateObj).doubleValue();
            double converted = amount * rate;

            // 천 단위 구분 + 환율까지 포함한 문자열로 반환
            return String.format("%,.2f %s = %,.2f %s (환율 1 %s = %.4f %s)",
                    amount, from.toUpperCase(), converted, to.toUpperCase(), from.toUpperCase(), rate, to.toUpperCase());

        } catch (Exception e) {
            return "환율 정보를 가져오지 못했습니다: " + e.getMessage();
        }
    }
}
