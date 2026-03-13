// src/pages/client/SupportChat.tsx
import { useState, useEffect, useRef } from "react";
import { useAuth } from "../../auth/AuthContext";
import { createStomp } from "../../ws/StompClient";

type ChatMessageUI = {
  from: "me" | "support";
  text: string;
  time: string;
};

export default function SupportChat() {
  const { username, userId } = useAuth();
  const [messages, setMessages] = useState<ChatMessageUI[]>([]);
  const [input, setInput] = useState("");

  const stompRef = useRef<any>(null);
  const boxRef = useRef<HTMLDivElement | null>(null);

  /* ---------------------------------------------------------
   * AUTOSCROLL WHEN MESSAGES CHANGE
   * --------------------------------------------------------- */
  useEffect(() => {
    if (boxRef.current) {
      boxRef.current.scrollTop = boxRef.current.scrollHeight;
    }
  }, [messages]);

  /* ---------------------------------------------------------
   * LOAD PERSISTENT HISTORY ON MOUNT
   * --------------------------------------------------------- */
  useEffect(() => {
    if (!userId) return;

    async function loadHistory() {
      try {
        const res = await fetch(`/ws-api/chat/${userId}`);
        const hist = await res.json();

        const parsed: ChatMessageUI[] = hist.map((m: any) => ({
          from: m.from === "client" ? "me" : "support",
          text: m.text,
          time: new Date(m.timestamp).toLocaleTimeString(),
        }));

        setMessages(parsed);
      } catch (err) {
        console.error("Failed to load chat history:", err);
      }
    }

    loadHistory();
  }, [userId]);

  /* ---------------------------------------------------------
   * SUBSCRIBE TO LIVE STOMP MESSAGES
   * --------------------------------------------------------- */
  useEffect(() => {
    if (!userId) return;

    stompRef.current = createStomp((client) => {
      const topic = `/topic/chat.${userId}`;

      client.subscribe(topic, (frame) => {
        const msg = JSON.parse(frame.body);

        setMessages((prev) => [
          ...prev,
          {
            from: msg.from === "client" ? "me" : "support",
            text: msg.text,
            time: new Date(msg.timestamp).toLocaleTimeString(),
          },
        ]);
      });
    });

    return () => {
      stompRef.current?.deactivate();
    };
  }, [userId]);

  /* ---------------------------------------------------------
   * SEND MESSAGE
   * --------------------------------------------------------- */
  const sendMessage = () => {
    if (!input.trim() || !userId) return;

    const timestamp = Date.now();

    // Immediately display in UI
    setMessages((prev) => [
      ...prev,
      { from: "me", text: input, time: new Date().toLocaleTimeString() },
    ]);

    // ✅ SEND CORRECT ChatMessage DTO
    stompRef.current?.publish({
      destination: "/app/chat.send",
      body: JSON.stringify({
        sessionId: userId,   // routing + history
        userId: userId,
        username: username,
        from: "client",     // ✅ FIXED (NOT sender)
        text: input,
        timestamp: timestamp,
      }),
    });

    setInput("");
  };

  /* ---------------------------------------------------------
   * RENDER UI
   * --------------------------------------------------------- */
  return (
    <div className="card">
      <h2>Customer Support Chat</h2>

      <div
        ref={boxRef}
        style={{
          height: 360,
          overflowY: "auto",
          padding: 12,
          borderRadius: 12,
          border: "1px solid rgba(255,255,255,.2)",
          background: "rgba(0,0,0,.25)",
        }}
      >
        {messages.map((m, i) => (
          <div
            key={i}
            style={{
              textAlign: m.from === "me" ? "right" : "left",
              marginBottom: 12,
            }}
          >
            <div
              style={{
                display: "inline-block",
                padding: "8px 12px",
                borderRadius: 12,
                background:
                  m.from === "me"
                    ? "rgba(61,163,110,.35)"
                    : "rgba(255,255,255,.12)",
              }}
            >
              {m.text}
            </div>
            <div style={{ fontSize: 10, opacity: 0.6 }}>{m.time}</div>
          </div>
        ))}
      </div>

      <div style={{ display: "flex", gap: 8, marginTop: 10 }}>
        <input
          className="input"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Write a message…"
          style={{ flex: 1 }}
        />
        <button className="btn" onClick={sendMessage}>
          Send
        </button>
      </div>
    </div>
  );
}
