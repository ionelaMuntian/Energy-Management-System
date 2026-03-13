// src/context/NotificationContext.tsx

import { createContext, useContext, useEffect, useState } from "react";
import { useAuth } from "../auth/AuthContext";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

type Notification = {
  deviceId: string;
  actualKwh: number;
  limitKwh: number;
  bucketStart: string;
  userId?: string;
};

const NotificationContext = createContext<{
  notifications: Notification[];
  clear: () => void;
} | null>(null);

export function NotificationProvider({ children }: { children: any }) {
  const { isAuthenticated, userId } = useAuth();
  const [notifications, setNotifications] = useState<Notification[]>([]);

  useEffect(() => {
    if (!isAuthenticated) return;

    // IMPORTANT:
    // SockJS must receive ONLY the path "/ws"
    // Vite proxy will forward it to ws://localhost:8086/ws
    const sock = new SockJS("/ws");

    const stomp = new Client({
      webSocketFactory: () => sock as any,
      reconnectDelay: 3000,
      debug: (msg) => console.log("[STOMP]", msg),
    });

    stomp.onConnect = () => {
      console.log("[STOMP] Connected to WebSocket Gateway");

      stomp.subscribe("/topic/notifications", (frame) => {
        try {
          const payload = JSON.parse(frame.body);

          // Only for logged user
          if (payload.userId && payload.userId !== userId) return;

          setNotifications((prev) => [...prev, payload]);
        } catch (err) {
          console.error("Invalid notification frame:", err);
        }
      });
    };

    stomp.onStompError = (frame) => {
      console.error("[STOMP] Broker error", frame.headers["message"]);
    };

    stomp.onWebSocketError = (err) => {
      console.error("[STOMP] WebSocket error:", err);
    };

    stomp.activate();

    return () => {
      stomp.deactivate();
      setNotifications([]);
    };
  }, [isAuthenticated, userId]);

  return (
    <NotificationContext.Provider
      value={{
        notifications,
        clear: () => setNotifications([]),
      }}
    >
      {children}
    </NotificationContext.Provider>
  );
}

export function useNotifications() {
  const ctx = useContext(NotificationContext);
  if (!ctx) throw new Error("NotificationContext missing");
  return ctx;
}
