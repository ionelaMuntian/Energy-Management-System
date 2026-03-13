import { useEffect, useState, useRef } from "react";
import { useAuth } from "../../auth/AuthContext";
import { createStomp } from "../../ws/StompClient";
import "./admin.css";

type ChatMessageUI = {
  username: string;
  text: string;
  timestamp: number;
  fromSupport: boolean;
};

export default function SupportConsole() {
  const { role } = useAuth();

  // Map<userId, ChatMessageUI[]>
  const [conversations, setConversations] = useState<Record<string, ChatMessageUI[]>>({});
  const [users, setUsers] = useState<string[]>([]);
  const [selectedUser, setSelectedUser] = useState<string>("");
  const [input, setInput] = useState("");

  const stompRef = useRef<any>(null);
  const boxRef = useRef<HTMLDivElement | null>(null);

  /* AUTO SCROLL WHEN ACTIVE WINDOW UPDATES */
  useEffect(() => {
    if (selectedUser && boxRef.current) {
      boxRef.current.scrollTop = boxRef.current.scrollHeight;
    }
  }, [selectedUser, conversations]);

  /* LOAD HISTORY FOR A USER */
  async function loadHistory(userId: string) {
    try {
      const res = await fetch(`/ws-api/chat/${userId}`);
      const hist = await res.json();

      const mapped = hist.map((m: any) => ({
        username: m.username,
        text: m.text,
        timestamp: m.timestamp,
        fromSupport: m.from !== "client",
      }));

      setConversations((prev) => ({
        ...prev,
        [userId]: mapped,
      }));
    } catch (err) {
      console.error("Failed to load chat history:", err);
    }
  }

  const openChat = (userId: string) => {
    setSelectedUser(userId);
    loadHistory(userId);
  };

  /* --------------------------------------------------------------------
     ADMIN SUBSCRIBES TO ALL CHAT MESSAGES FROM RABBIT: /topic/chat.admin
     -------------------------------------------------------------------- */
  useEffect(() => {
    if (role !== "ADMIN") return;

    stompRef.current = createStomp((client) => {
      client.subscribe("/topic/chat.admin", (frame) => {
        const msg = JSON.parse(frame.body);

        const userId = msg.userId || msg.sessionId;
        const username = msg.username || userId;

        // Register user if first time seen
        setUsers((prev) =>
          prev.includes(userId) ? prev : [...prev, userId]
        );

        // Build UI object
        const ui: ChatMessageUI = {
          username,
          text: msg.text,
          timestamp: msg.timestamp,
          fromSupport: msg.from !== "client",
        };

        // Append message to correct conversation
        setConversations((prev) => {
          const prevMsgs = prev[userId] || [];
          return {
            ...prev,
            [userId]: [...prevMsgs, ui],
          };
        });
      });
    });

    return () => stompRef.current?.deactivate();
  }, [role]);

  /* SEND A SUPPORT MESSAGE */
  const sendMessage = () => {
    if (!selectedUser || !input.trim()) return;

    const timestamp = Date.now();

    // Add message to UI immediately
    const supportMsg: ChatMessageUI = {
      username: "support",
      text: input,
      timestamp,
      fromSupport: true,
    };

    setConversations((prev) => {
      const prevMsgs = prev[selectedUser] || [];
      return {
        ...prev,
        [selectedUser]: [...prevMsgs, supportMsg],
      };
    });

    // Send to backend
    stompRef.current.publish({
      destination: "/app/chat.send",
      body: JSON.stringify({
        sessionId: selectedUser,
        userId: selectedUser,
        username: "support",
        from: "support",
        text: input,
        timestamp,
      }),
    });

    setInput("");
  };

  /* -----------------------------------
     RENDERING
     ----------------------------------- */

  const activeMessages = conversations[selectedUser] || [];

  return (
    <div
      className="card"
      style={{ display: "grid", gridTemplateColumns: "260px 1fr", gap: 16 }}
    >
      {/* USER LIST */}
      <div
        style={{
          borderRight: "1px solid rgba(255,255,255,.15)",
          paddingRight: 12,
        }}
      >
        <h3>Active Chats</h3>

        {users.length === 0 && <p>No active users yet.</p>}

        {users.map((u) => (
          <div
            key={u}
            onClick={() => openChat(u)}
            style={{
              cursor: "pointer",
              padding: "10px",
              marginBottom: 6,
              background:
                selectedUser === u
                  ? "rgba(255,255,255,.15)"
                  : "rgba(255,255,255,.05)",
              borderRadius: 6,
            }}
          >
            {u}
          </div>
        ))}
      </div>

      {/* CHAT WINDOW */}
      <div style={{ display: "flex", flexDirection: "column" }}>
        <h3>Conversation</h3>

        <div
          ref={boxRef}
          style={{
            flex: 1,
            padding: 12,
            borderRadius: 10,
            border: "1px solid rgba(255,255,255,.2)",
            overflowY: "auto",
            background: "rgba(255,255,255,.05)",
          }}
        >
          {activeMessages.map((m, i) => (
            <div
              key={i}
              style={{
                marginBottom: 10,
                textAlign: m.fromSupport ? "right" : "left",
              }}
            >
              <strong
                style={{
                  color: m.fromSupport ? "#bbffbb" : "#ffbbbb",
                }}
              >
                {m.fromSupport ? "Support" : m.username}
              </strong>
              <div>{m.text}</div>
              <div style={{ fontSize: 10, opacity: 0.6 }}>
                {new Date(m.timestamp).toLocaleTimeString()}
              </div>
            </div>
          ))}
        </div>

        {/* INPUT AREA */}
        <div style={{ display: "flex", gap: 8, marginTop: 10 }}>
          <input
            className="input"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Write a reply…"
            style={{ flex: 1 }}
          />
          <button className="btn" onClick={sendMessage}>
            Send
          </button>
        </div>
      </div>
    </div>
  );
}
