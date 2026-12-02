"""Fetch candidate food photos from Openverse (Wikimedia + Flickr CC pools).

Downloads several candidates per slot into food-photos/candidates/ so the best
shot can be picked by eye, then promoted into food-photos/raw/.
"""

import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor

API = "https://api.openverse.org/v1/images/"
UA = "ChashikaAssetBot/1.0 (offline cooking app asset fetch)"
OUT = "food-photos/candidates"

# slot -> (search query, extra query terms that must appear in title/tags)
SLOTS = {
    "rice_3": "sabzi polo",
    "rice_4": "lubia polo",
    "rice_5": "persian rice chelow saffron",
    "stew_3": "fesenjan",
    "stew_4": "khoresh bademjan",
    "stew_5": "persian stew bowl",
    "kabab_3": "kabab barg",
    "kabab_4": "shish kebab grilled skewers",
    "soup_2": "ash soup persian",
    "soup_3": "barley soup bowl",
    "soup_4": "lentil soup bowl",
    "salad_3": "salad olivieh",
    "salad_4": "cucumber yogurt salad",
    "dessert_1": "sholeh zard saffron rice pudding",
    "dessert_3": "faloodeh bastani",
    "dessert_4": "baklava persian sweets",
    "drink_1": "doogh yogurt drink glass",
    "drink_2": "persian tea glass estekan",
    "drink_3": "mint lemonade glass",
    "breakfast_1": "omelette tomato eggs pan",
    "breakfast_2": "persian breakfast cheese walnut bread",
    "breakfast_3": "scrambled eggs breakfast plate",
    "appetizer_3": "mirza ghasemi",
    "appetizer_4": "stuffed grape leaves dolma",
    "bread_1": "barbari bread",
    "bread_2": "sangak bread",
    "pasta_2": "pesto pasta plate",
    "pizza_2": "pepperoni pizza slice",
    "seafood_2": "grilled shrimp plate",
    "generic_1": "persian sofreh food spread",
    "generic_2": "rice stew plate top view",
    "generic_3": "middle eastern mezze table",
}

BLOCK = re.compile(r"(logo|icon|map|diagram|chart|poster|cover|scan|document|menu|sign|packag|label|clipart|drawing|illustration)", re.I)


def fetch(url, timeout=90, tries=4):
    delay = 2.0
    last = None
    for _ in range(tries):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(req, timeout=timeout) as response:
                return response.read()
        except urllib.error.HTTPError as exc:
            last = exc
            if exc.code in (429, 500, 502, 503):
                wait = float(exc.headers.get("Retry-After") or delay)
                time.sleep(min(wait, 25))
                delay *= 2
                continue
            raise
        except Exception as exc:  # noqa: BLE001
            last = exc
            time.sleep(delay)
            delay *= 2
    raise last


def search(query, count=6):
    params = {
        "q": query,
        "license_type": "all-cc",
        "page_size": str(count),
        "size": "large",
        "mature": "false",
    }
    raw = fetch(API + "?" + urllib.parse.urlencode(params), timeout=45)
    return json.loads(raw.decode("utf-8")).get("results") or []


def main():
    os.makedirs(OUT, exist_ok=True)
    only = sys.argv[1:] or None
    credits_path = "food-photos/candidates.json"
    credits = {}
    if os.path.exists(credits_path):
        try:
            with open(credits_path, encoding="utf-8") as handle:
                credits = json.load(handle)
        except Exception:  # noqa: BLE001
            credits = {}

    def existing(slot):
        return [f for f in os.listdir(OUT) if f.startswith(slot + "_")]

    def save(slot, index, url, meta):
        target = os.path.join(OUT, f"{slot}_{index}.jpg")
        try:
            data = fetch(url, timeout=120)
            if len(data) < 25000:
                return None
            with open(target, "wb") as handle:
                handle.write(data)
            record = dict(meta)
            record.update({"slot": slot})
            print("ok", f"{slot}_{index}", "|", meta.get("license"), "|", meta.get("provider"), "|", (meta.get("title") or "")[:48], flush=True)
            return (f"{slot}_{index}", record)
        except Exception as exc:  # noqa: BLE001
            print("  fail", f"{slot}_{index}", type(exc).__name__, flush=True)
            return None

    for slot, query in SLOTS.items():
        if only and slot not in only:
            continue
        have = len(existing(slot))
        if have >= 3:
            print("skip", slot, flush=True)
            continue
        try:
            results = search(query, count=10)
        except Exception as exc:  # noqa: BLE001
            print("SEARCH-FAILED", slot, type(exc).__name__, flush=True)
            continue

        jobs = []
        index = have
        for result in results:
            if len(jobs) >= 3 - have:
                break
            title = result.get("title") or ""
            if BLOCK.search(title):
                continue
            if result.get("filetype") not in ("jpg", "jpeg", "png"):
                continue
            if (result.get("width") or 0) < 900 or (result.get("height") or 0) < 600:
                continue
            if (result.get("filesize") or 0) > 12_000_000:
                continue
            url = result.get("url")
            if not url:
                continue
            index += 1
            meta = {
                "query": query,
                "title": title,
                "creator": result.get("creator"),
                "license": result.get("license"),
                "license_version": result.get("license_version"),
                "page": result.get("foreign_landing_url"),
                "provider": result.get("provider"),
                "width": result.get("width"),
                "height": result.get("height"),
            }
            jobs.append((slot, index, url, meta))

        if jobs:
            with ThreadPoolExecutor(max_workers=3) as pool:
                for outcome in pool.map(lambda j: save(*j), jobs):
                    if outcome:
                        credits[outcome[0]] = outcome[1]

        with open(credits_path, "w", encoding="utf-8") as handle:
            json.dump(credits, handle, ensure_ascii=False, indent=2)
        time.sleep(0.8)

    with open(credits_path, "w", encoding="utf-8") as handle:
        json.dump(credits, handle, ensure_ascii=False, indent=2)
    print("done", len(credits), "candidates", flush=True)


if __name__ == "__main__":
    main()
