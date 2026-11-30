#!/usr/bin/env python3
"""本地模拟 OpenAI 兼容接口，用于无 API Key 时联调 AI 侍酒师流程。

特点：
- 会读取应用发来的「在售菜单」，只从菜单里挑菜，返回结构化 JSON；
- 会参考人数 / 预算 / 场合 / 口味 / 忌口，并做随机搭配，所以每次生成都不一样；
- 「再调一版」时会参考上一版菜名，尽量换掉其中一部分。

用法：
    python3 tools/mock_ai_server.py 8901
然后把应用设置页的 Base URL 改成 http://10.0.2.2:8901/v1（模拟器）
或 http://<电脑局域网IP>:8901/v1（真机）。
"""
import json
import random
import re
import sys
from http.server import BaseHTTPRequestHandler, HTTPServer

REASONS = {
    "前菜": ["清爽开场，不压住后面的主菜", "酸度明亮，适合作为第一道", "分量轻，给主菜留出空间"],
    "主菜": ["本季点单率最高的一道", "火候稳定，适合第一次来", "风味饱满，是这桌的主角"],
    "牛排": ["熟成到位，边缘焦香是精华", "油脂分布均匀，建议分享", "炭火直烤，只佐海盐"],
    "甜品": ["甜度克制，收尾不腻", "餐后一小份刚刚好", "搭配咖啡更完整"],
    "饮品": ["单宁柔和，不抢菜的味道", "气泡感清爽，适合全程佐餐", "香气干净，收尾利落"],
}

TIPS = [
    "前菜上桌后 3 分钟内食用，主菜建议两人分食。",
    "先上前菜与饮品，主菜出炉后立即享用，甜品最后上。",
    "牛排静置 2 分钟再切，肉汁更稳定。",
    "如需调整上菜节奏，可随时招呼侍者。",
]


def parse_menu(text):
    marker = "菜单（只能使用这些 id）："
    if marker not in text:
        return []
    raw = text.split(marker, 1)[1].strip()
    start, end = raw.find("["), raw.rfind("]")
    if start < 0 or end < 0:
        return []
    try:
        data = json.loads(raw[start:end + 1])
        return data if isinstance(data, list) else []
    except json.JSONDecodeError:
        return []


def parse_int(pattern, text, default):
    found = re.search(pattern, text)
    return int(found.group(1)) if found else default


def build_plan(text):
    menu = parse_menu(text)
    if not menu:
        return None

    guests = parse_int(r"用餐人数：(\d+)", text, 2)
    budget = parse_int(r"人均预算：(\d+)", text, 600)
    occasion_match = re.search(r"场合：(.+)", text)
    occasion = occasion_match.group(1).strip() if occasion_match else "约会"
    tastes_match = re.search(r"口味偏好：(.+)", text)
    tastes = tastes_match.group(1).strip() if tastes_match else ""
    avoid_match = re.search(r"忌口/不吃：(.+)", text)
    avoid = avoid_match.group(1).strip() if avoid_match else ""
    refine_match = re.search(r"本轮调整要求：(.+)", text)
    refine = refine_match.group(1).strip() if refine_match else ""
    previous_names = []
    prev_match = re.search(r"上一版方案：(.+)", text)
    if prev_match:
        previous_names = [n.strip() for n in prev_match.group(1).split("、") if n.strip()]

    def tags_of(dish):
        return dish.get("tags") or []

    # ---- 忌口过滤 ----
    blocked = set()
    if any(k in avoid for k in ("海鲜", "生食", "鱼", "虾", "贝")):
        blocked.update({"含海鲜", "生食", "含鱼子酱"})
    if any(k in avoid for k in ("酒精", "酒", "不喝")):
        blocked.update({"含酒精"})
    if any(k in avoid for k in ("奶", "乳")):
        blocked.update({"奶制品", "含奶"})
    if "麸质" in avoid:
        blocked.update({"含麸质"})

    candidates = [
        d for d in menu
        if not any(t in blocked for t in tags_of(d))
    ]
    vegetarian = "素" in avoid
    if vegetarian:
        veg = [d for d in candidates if any("素食" in t for t in tags_of(d))]
        if veg:
            candidates = veg

    # 「再调一版」时尽量换掉上一版的一部分
    if refine and previous_names:
        fresh = [d for d in candidates if d["name"] not in previous_names]
        if len(fresh) >= 3:
            candidates = fresh

    if "去掉酒精" in refine:
        candidates = [d for d in candidates if "含酒精" not in tags_of(d)]
    if "清淡" in refine:
        light = [d for d in candidates if any(k in " ".join(tags_of(d)) for k in ("素食", "温热", "清爽"))]
        if light:
            candidates = light

    by_cat = {}
    for dish in candidates:
        by_cat.setdefault(dish.get("category", "其他"), []).append(dish)

    def pick(category):
        pool = by_cat.get(category) or []
        return random.choice(pool) if pool else None

    chosen = []
    starter = pick("前菜")
    if starter:
        chosen.append(starter)
    main = pick("主菜") or pick("牛排")
    if main:
        chosen.append(main)
    if not any(d.get("category") == "牛排" for d in chosen) and random.random() < 0.45:
        steak = pick("牛排")
        if steak:
            chosen.append(steak)
    dessert = pick("甜品")
    if dessert and random.random() < 0.9:
        chosen.append(dessert)
    if len(chosen) < 3:
        for dish in random.sample(candidates, min(3, len(candidates))):
            if dish not in chosen:
                chosen.append(dish)
            if len(chosen) >= 3:
                break

    # 明确要求「加一道甜品」时，即使上一版已有甜品也补一道
    if "甜品" in refine and not any(d.get("category") == "甜品" for d in chosen):
        extra = pick("甜品")
        if extra:
            chosen.append(extra)

    # ---- 预算控制：超太多就去掉甜品/最贵的一道 ----
    cap = budget * guests * 1.25
    def total_of(items):
        return sum(int(d.get("price", 0)) for d in items)

    if total_of(chosen) > cap and len(chosen) > 3:
        chosen = sorted(chosen, key=lambda d: int(d.get("price", 0)))
        while total_of(chosen) > cap and len(chosen) > 3:
            chosen.pop()
    chosen.sort(key=lambda d: list(REASONS.keys()).index(d.get("category")) if d.get("category") in REASONS else 9)

    # ---- 饮品 ----
    wine = None
    drinks = [d for d in candidates if d.get("category") == "饮品" and "含酒精" not in tags_of(d)] \
        if "酒精" in avoid or "去掉酒精" in refine else \
        [d for d in candidates if d.get("category") == "饮品"]
    if drinks and random.random() < 0.8 and total_of(chosen) + int(drinks[0].get("price", 0)) <= cap:
        wine = random.choice(drinks)

    taste_word = next((t for t in ("海鲜", "清爽", "浓郁", "牛排", "素食", "小酌") if t in tastes), "当季")
    titles = [
        f"{occasion} · {taste_word}主场",
        f"{guests}人{taste_word}小宴",
        f"主厨{taste_word}搭配",
        f"{occasion}私享菜单",
    ]
    title = random.choice(titles)
    summary = f"以{chosen[0]['name']}开场，{chosen[-1]['name']}收尾，按{guests}人、人均¥{budget}的预算搭配。"
    courses = [
        {"dishId": d["id"], "reason": random.choice(REASONS.get(d.get("category"), ["侍酒师推荐"]))}
        for d in chosen
    ]
    pairing = (f"{wine['name']}风味干净，与这桌菜都不冲突" if wine
               else "以气泡水或茶佐餐，保持味蕾清爽")
    tips = random.choice(TIPS)
    if refine:
        tips = f"已按「{refine}」调整。" + tips

    return {
        "title": title,
        "summary": summary,
        "courses": courses,
        "wineId": wine["id"] if wine else "",
        "pairing": pairing,
        "tips": tips,
    }


PLAN_FALLBACK = {
    "title": "主厨当日精选",
    "summary": "以清爽前菜开场，主菜与甜品收尾，口味与分量都克制。",
    "courses": [
        {"dishId": "s1", "reason": "当日空运生蚝，酸度开场不压味"},
        {"dishId": "m1", "reason": "蓝龙虾慢煮，是这桌的主角"},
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

        if "只回复两个字" in user_text:
            content = "正常"
        else:
            plan = build_plan(user_text) or PLAN_FALLBACK
            content = json.dumps(plan, ensure_ascii=False)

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
