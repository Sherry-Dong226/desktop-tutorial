#!/usr/bin/env python3
"""本地模拟 OpenAI 兼容接口，用于无 API Key 时联调 AI 侍酒师流程。

用法：
    python3 tools/mock_ai_server.py 8901
然后把应用设置页的 Base URL 改成 http://10.0.2.2:8901/v1（模拟器）
或 http://<电脑局域网IP>:8901/v1（真机）。
"""
import json
import sys
from http.server import BaseHTTPRequestHandler, HTTPServer

PLAN = {
    "title": "江景双人 · 海鲜主场",
    "summary": "以清爽的生蚝开场，龙虾做主菜，金箔巧克力塔收尾，甜度与酸度都克制。",
    "courses": [
        {"dishId": "s1", "reason": "当日空运生蚝，酸度开场不压味"},
        {"dishId": "m1", "reason": "蓝龙虾慢煮，约会场合的主角"},
        {"dishId": "d1", "reason": "黑巧慕斯收尾，甜度克制"},
    ],
    "wineId": "w1",
    "pairing": "黑皮诺单宁轻柔，配龙虾和巧克力都不抢味",
    "tips": "生蚝上桌后 3 分钟内食用，龙虾建议两人分食",
}


class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        length = int(self.headers.get("Content-Length", "0"))
        body = self.rfile.read(length).decode("utf-8", "ignore")
        try:
            payload = json.loads(body)
        except json.JSONDecodeError:
            payload = {}

        messages = payload.get("messages", [])
        user_text = ""
        for message in messages:
            if message.get("role") == "user":
                user_text = message.get("content", "")

        content = "正常" if "只回复两个字" in user_text else json.dumps(PLAN, ensure_ascii=False)

        response = {
            "id": "mock-1",
            "object": "chat.completion",
            "model": payload.get("model", "deepseek-chat"),
            "choices": [
                {
                    "index": 0,
                    "message": {"role": "assistant", "content": content},
                    "finish_reason": "stop",
                }
            ],
            "usage": {"prompt_tokens": 128, "completion_tokens": 96, "total_tokens": 224},
        }

        data = json.dumps(response, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def log_message(self, fmt, *args):
        sys.stderr.write("[mock-ai] " + fmt % args + "\n")


if __name__ == "__main__":
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8901
    print(f"mock AI server listening on http://0.0.0.0:{port}/v1")
    HTTPServer(("0.0.0.0", port), Handler).serve_forever()
