"""Rebuild attribution entries for photos fetched before credits.json existed.

Queries Commons by exact file title and merges license/artist/page metadata
into food-photos/credits.json. Safe to re-run.
"""

import json
import os
import re
import time
import urllib.error
import urllib.parse
import urllib.request

API = "https://commons.wikimedia.org/w/api.php"
UA = "ChashikaAssetBot/1.0 (offline cooking app asset fetch)"
CREDITS = "food-photos/credits.json"

TITLES = {
    "rice_1": "File:Zereshk polo - Riso con crespini.jpg",
    "rice_2": "File:Baghala polo.jpg",
    "stew_1": "File:Ghormeh Sabzi.JPG",
    "stew_2": "File:Gheymeh stew.jpg",
    "stew_3": "File:Khoresht-e fesenjan.jpg",
    "kabab_1": "File:Kabab koobideh 2012.jpg",
    "kabab_2": "File:Jujeh Kabob.JPG",
    "kabab_3": "File:Best galauti and lakhnawi kababs in Delhi.jpg",
    "soup_1": "File:Ash Reshteh.JPG",
    "salad_1": "File:Unmixed-shirazi-salad-iran-flag.jpg",
    "salad_2": "File:Small Salad Bowl - One Market, One Garden Brighton 2025.jpg",
    "dessert_1": "File:Shole-zrad-2014.JPG",
}


def clean(html):
    text = re.sub(r"<[^>]+>", "", html or "")
    return re.sub(r"\s+", " ", text).strip()


def fetch(url, tries=4):
    delay = 4.0
    last = None
    for _ in range(tries):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(req, timeout=50) as response:
                return response.read()
        except urllib.error.HTTPError as exc:
            last = exc
            if exc.code in (429, 500, 502, 503):
                time.sleep(min(float(exc.headers.get("Retry-After") or delay), 30))
                delay *= 2
                continue
            raise
        except Exception as exc:  # noqa: BLE001
            last = exc
            time.sleep(delay)
            delay *= 2
    raise last


def main():
    with open(CREDITS, encoding="utf-8") as handle:
        credits = json.load(handle)
    known = {c["name"] for c in credits}

    for name, title in TITLES.items():
        if name in known:
            continue
        params = {
            "action": "query",
            "titles": title,
            "prop": "imageinfo",
            "iiprop": "url|extmetadata",
            "format": "json",
        }
        url = API + "?" + urllib.parse.urlencode(params)
        try:
            data = json.loads(fetch(url).decode("utf-8"))
            pages = (data.get("query") or {}).get("pages") or {}
            page = next(iter(pages.values()))
            info = (page.get("imageinfo") or [{}])[0]
            meta = info.get("extmetadata") or {}
            record = {
                "name": name,
                "title": page.get("title", title),
                "url": info.get("url"),
                "page": info.get("descriptionurl"),
                "license": clean((meta.get("LicenseShortName") or {}).get("value")),
                "artist": clean((meta.get("Artist") or {}).get("value")),
            }
            credits.append(record)
            print("ok", name, "|", record["license"], "|", record["title"], flush=True)
        except Exception as exc:  # noqa: BLE001
            print("FAILED", name, type(exc).__name__, flush=True)
        finally:
            with open(CREDITS, "w", encoding="utf-8") as handle:
                json.dump(credits, handle, ensure_ascii=False, indent=2)
        time.sleep(2)

    print("total", len(credits), flush=True)


if __name__ == "__main__":
    main()
