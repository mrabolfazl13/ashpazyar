import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

API = "https://commons.wikimedia.org/w/api.php"
UA = "ChashikaAssetBot/1.0 (offline cooking app asset fetch; contact: dev@localhost)"
OUT = "food-photos/raw"

ITEMS = [
    ("rice_1", "zereshk polo"),
    ("rice_2", "baghali polo"),
    ("rice_3", "sabzi polo mahi"),
    ("stew_1", "ghormeh sabzi"),
    ("stew_2", "gheymeh"),
    ("stew_3", "fesenjan"),
    ("kabab_1", "koobideh kabab"),
    ("kabab_2", "jujeh kabab"),
    ("kabab_3", "kabab barg"),
    ("soup_1", "ash reshteh"),
    ("soup_2", "mushroom soup bowl"),
    ("salad_1", "salad shirazi"),
    ("salad_2", "garden salad bowl"),
    ("dessert_1", "sholeh zard"),
    ("dessert_2", "persian halva"),
    ("drink_1", "doogh yogurt drink"),
    ("drink_2", "saffron tea glass"),
    ("breakfast_1", "tomato omelette pan"),
    ("breakfast_2", "persian breakfast bread cheese"),
    ("appetizer_1", "kashk bademjan"),
    ("appetizer_2", "hummus bowl"),
    ("bread_1", "barbari bread"),
    ("pasta_1", "pasta tomato basil"),
    ("pizza_1", "margherita pizza"),
    ("seafood_1", "grilled fish lemon"),
    ("generic_1", "persian food sofreh"),
    ("generic_2", "rice and stew bowl"),
    # gap fillers (second pass)
    ("rice_4", "lubia polo"),
    ("rice_5", "persian chelow rice saffron"),
    ("stew_4", "khoresh bademjan"),
    ("stew_5", "persian stew bowl close up"),
    ("kabab_4", "chenjeh kabab"),
    ("soup_3", "lentil soup bowl"),
    ("soup_4", "barley soup"),
    ("salad_3", "olivieh salad"),
    ("salad_4", "cucumber tomato onion salad"),
    ("dessert_3", "faloodeh"),
    ("dessert_4", "persian pastry sweets"),
    ("drink_2", "tea glass estekan"),
    ("drink_3", "mint lemonade glass"),
    ("breakfast_2", "persian breakfast feta walnut"),
    ("breakfast_3", "scrambled eggs tomato plate"),
    ("appetizer_3", "mirza ghasemi"),
    ("appetizer_4", "dolma stuffed vine leaves"),
    ("bread_2", "sangak bread"),
    ("pasta_2", "pesto pasta plate"),
    ("pizza_2", "pepperoni pizza"),
    ("seafood_2", "grilled shrimp plate"),
    ("generic_3", "middle eastern mezze spread"),
]

BLOCK = re.compile(r"(logo|icon|map|diagram|chart|poster|cover|scan|document|menu|sign|packag|label|box|can|bottle)", re.I)


def fetch(url, timeout=60, tries=5):
    """GET with exponential backoff so Commons rate limits (429) do not abort the run."""
    delay = 3.0
    last = None
    for attempt in range(tries):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(req, timeout=timeout) as response:
                return response.read()
        except urllib.error.HTTPError as exc:
            last = exc
            if exc.code in (429, 503, 502, 500):
                wait = float(exc.headers.get("Retry-After") or delay)
                time.sleep(min(wait, 30))
                delay *= 2
                continue
            raise
        except Exception as exc:  # noqa: BLE001
            last = exc
            time.sleep(delay)
            delay *= 2
    raise last


def api(params):
    params = dict(params)
    params["format"] = "json"
    time.sleep(1.2)
    raw = fetch(API + "?" + urllib.parse.urlencode(params), timeout=40)
    return json.loads(raw.decode("utf-8"))


def clean(html):
    text = re.sub(r"<[^>]+>", "", html or "")
    return re.sub(r"\s+", " ", text).strip()


def candidates(query):
    data = api({
        "action": "query",
        "generator": "search",
        "gsrsearch": query,
        "gsrnamespace": "6",
        "gsrlimit": "8",
        "prop": "imageinfo",
        "iiprop": "url|size|mime|extmetadata",
        "iiurlwidth": "1000",
    })
    pages = (data.get("query") or {}).get("pages") or {}
    ordered = sorted(pages.values(), key=lambda p: p.get("index", 99))
    for page in ordered:
        info = (page.get("imageinfo") or [{}])[0]
        title = page.get("title", "")
        if BLOCK.search(title):
            continue
        if info.get("mime") not in ("image/jpeg", "image/png"):
            continue
        if (info.get("width") or 0) < 600 or (info.get("height") or 0) < 600:
            continue
        url = info.get("thumburl") or info.get("url")
        if not url:
            continue
        meta = info.get("extmetadata") or {}
        yield {
            "title": title,
            "url": url,
            "page": info.get("descriptionurl"),
            "license": clean((meta.get("LicenseShortName") or {}).get("value")),
            "artist": clean((meta.get("Artist") or {}).get("value")),
            "width": info.get("width"),
            "height": info.get("height"),
        }


def main():
    os.makedirs(OUT, exist_ok=True)
    credits = []
    credits_path = "food-photos/credits.json"
    if os.path.exists(credits_path):
        try:
            with open(credits_path, encoding="utf-8") as handle:
                credits = json.load(handle)
        except Exception:  # noqa: BLE001
            credits = []
    seen = {c["name"] for c in credits}
    only = sys.argv[1:] or None
    for name, query in ITEMS:
        if only and name not in only:
            continue
        target = os.path.join(OUT, name + ".jpg")
        if os.path.exists(target) and os.path.getsize(target) > 20000:
            print("skip", name)
            continue
        chosen = None
        try:
            pool = list(candidates(query))
        except Exception as exc:  # noqa: BLE001
            print("SEARCH-FAILED", name, type(exc).__name__)
            continue
        for cand in pool:
            try:
                data = fetch(cand["url"], timeout=90)
                if len(data) < 20000:
                    continue
                with open(target, "wb") as handle:
                    handle.write(data)
                chosen = cand
                break
            except Exception as exc:  # noqa: BLE001
                print("  retry", name, type(exc).__name__)
        if chosen:
            chosen["name"] = name
            chosen["query"] = query
            chosen["file"] = target
            credits = [c for c in credits if c["name"] != name] + [chosen]
            print("ok", name, "|", chosen["license"], "|", chosen["title"][:60])
        else:
            print("FAILED", name)
        with open(credits_path, "w", encoding="utf-8") as handle:
            json.dump(credits, handle, ensure_ascii=False, indent=2)
    with open(credits_path, "w", encoding="utf-8") as handle:
        json.dump(credits, handle, ensure_ascii=False, indent=2)
    print("total", len(credits))


if __name__ == "__main__":
    main()
