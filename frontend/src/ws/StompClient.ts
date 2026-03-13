import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

export function createStomp(onConnected: (client: Client) => void) {
  const stomp = new Client({
    webSocketFactory: () => new SockJS("/ws"),
    reconnectDelay: 3000,
    debug: (msg) => console.log("[STOMP]", msg)
  });

  stomp.onConnect = () => {
    console.log("[STOMP] Connected");
    onConnected(stomp);
  };

  stomp.onStompError = (err) => {
    console.error("[STOMP ERROR]", err);
  };

  stomp.activate();
  return stomp;
}
