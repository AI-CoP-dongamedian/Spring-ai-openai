// 백엔드 호출을 한 곳에 모아두는 모듈 (컴포넌트는 이 함수만 쓰면 됨)
export async function sendMessage(message) {
    // POST /chat 으로 사용자 메시지를 JSON 본문에 담아 전송
    const res = await fetch('/chat', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({message}),
    });

    // 200대 응답이 아니면 에러 발생 → 호출 측(App.jsx)에서 catch
    if (!res.ok) {
        throw new Error('서버 오류: ' + res.status);
    }

    // 백엔드 응답 { reply: "..." } 에서 reply만 꺼내 반환
    const data = await res.json();
    return data.reply;
}