import {useEffect, useRef, useState} from 'react';
import {sendMessage} from './api';

// 챗봇 화면 컴포넌트
export default function App() {
    // 대화 내역: { role: 'user' | 'assistant', text: string } 배열
    const [messages, setMessages] = useState([
        {role: 'assistant', text: '안녕하세요! 날씨나 환율을 물어보세요. 예) 서울 날씨 알려줘'},
    ]);

    const [input, setInput] = useState('');     // 입력창 내용
    const [loading, setLoading] = useState(false);  // 응답 대기 중 여부
    const bottomRef = useRef(null);     // 자동 스크롤 기준점

    // 메시지 추가될 때마다 맨 아래로 스크롤
    useEffect(() => {
        bottomRef.current?.scrollIntoView({behavior: 'smooth'});
    }, [messages, loading]);

    // 전송 처리
    async function handleSend() {
        const text = input.trim();
        if (!text || loading) return;   // 빈 입력/응답 대기 중이면 무시

        // 1) 사용자 메시지를 화면에 먼저 추가
        setMessages((prev) => [...prev, {role: 'user', text}]);
        setInput('');
        setLoading(true);

        try {
            // 2) 백엔드 호출 → 3) 응답을 assistant 메시지로 추가
            const reply = await sendMessage(text);
            setMessages((prev) => [...prev, {role: 'assistant', text: reply}]);

        } catch (e) {
            // 실패 시 에러 메시지를 말풍선으로 표시
            setMessages((prev) => [
                ...prev,
                {role: 'assistant', text: '⚠️ ' + e.message},
            ]);
        } finally {
            setLoading(false);
        }
    }

    // Enter 전송 (Shift+Enter는 줄바꿈 허용)
    function handleKeyDown(e) {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            handleSend();
        }
    }

    return (
        <div className="chat-app">
            <header className="chat-header">🌤️ 날씨 / 환율 챗봇</header>

            <div className="chat-messages">
                {messages.map((m, i) => (
                    <div key={i} className={`bubble ${m.role}`}>
                        {m.text}
                    </div>
                ))}
                {loading && <div className="bubble assistant loading">입력 중…</div>}
                <div ref={bottomRef}/>
            </div>

            <div className="chat-input">
                <input
                    type="text"
                    value={input}
                    placeholder="메시지를 입력하세요"
                    onChange={(e) => setInput(e.target.value)}
                    onKeyDown={handleKeyDown}
                    disabled={loading}
                />
                <button onClick={handleSend} disabled={loading || !input.trim()}>
                    전송
                </button>
            </div>
        </div>
    );
}