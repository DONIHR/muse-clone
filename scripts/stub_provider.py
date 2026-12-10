#!/usr/bin/env python3
"""Provider tiruan OpenAI-compatible untuk menguji aplikasi tanpa API key asli.

/models            -> satu model
/chat/completions  -> panggilan pertama: tool_call open_url; berikutnya: jawaban teks
"""
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

MODEL = "musesai-test"


class H(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def log_message(self, fmt, *a):
        print("STUB", fmt % a, flush=True)

    def _send(self, code, obj):
        b = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(b)))
        self.end_headers()
        self.wfile.write(b)

    def do_GET(self):
        if self.path.rstrip("/").endswith("/models"):
            return self._send(200, {"object": "list", "data": [{"id": MODEL, "object": "model"}]})
        self._send(404, {"error": {"message": "tidak ada"}})

    def do_POST(self):
        n = int(self.headers.get("Content-Length") or 0)
        req = json.loads(self.rfile.read(n) or b"{}")
        msgs = req.get("messages") or []
        has_tool_result = any(m.get("role") == "tool" for m in msgs)
        print("CHAT len=%d tool_result=%s" % (len(msgs), has_tool_result), flush=True)

        if not has_tool_result:
            msg = {
                "role": "assistant",
                "content": "Baik, saya buka dulu example.com.",
                "tool_calls": [{
                    "id": "call_1",
                    "type": "function",
                    "function": {"name": "open_url", "arguments": json.dumps({"url": "https://example.com"})},
                }],
            }
        else:
            msg = {
                "role": "assistant",
                "content": "Selesai. Halaman Example Domain sudah terbuka dan terbaca. "
                           "Judul: Example Domain. Tidak ada tombol yang perlu diklik.",
            }
        self._send(200, {
            "id": "chatcmpl-stub",
            "object": "chat.completion",
            "model": MODEL,
            "choices": [{"index": 0, "message": msg, "finish_reason": "stop"}],
        })


if __name__ == "__main__":
    print("stub provider di 0.0.0.0:8123", flush=True)
    ThreadingHTTPServer(("0.0.0.0", 8123), H).serve_forever()