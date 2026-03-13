// src/ws/WebSocketClient.ts

export class WebSocketClient {
  private client: WebSocket | null = null;

  constructor(
    private path: string,            // e.g. "/ws/notify" or "/ws/chat"
    private onMessage: (msg: any) => void
  ) {
    this.connect();
  }

  private buildUrl(): string {
    const loc = window.location;

    const protocol = loc.protocol === "https:" ? "wss:" : "ws:";

    // IMPORTANT:
    // Use hostname and port; append path exactly as passed.
    return `${protocol}//${loc.hostname}:${loc.port}${this.path}`;
  }

  private connect() {
    const url = this.buildUrl();
    console.log("[WebSocket] connecting to", url);

    this.client = new WebSocket(url);

    this.client.onopen = () => {
      console.log("[WebSocket] connected:", url);
    };

    this.client.onmessage = (evt) => {
      try {
        this.onMessage(JSON.parse(evt.data));
      } catch {
        console.error("Invalid WS message", evt.data);
      }
    };

    this.client.onclose = () => {
      console.warn("[WebSocket] disconnected:", url);
      setTimeout(() => this.connect(), 2000);
    };

    this.client.onerror = (e) => {
      console.error("[WebSocket] error:", e);
    };
  }

  sendJson(obj: any) {
    this.client?.send(JSON.stringify(obj));
  }
}
