#!/usr/bin/env python3
"""Report script-based item requirements and consumption amounts.

This is intentionally report-only.  It does not modify JavaScript or WZ data.
It looks for numeric haveItem(itemId, quantity) and gainItem(itemId, -quantity)
calls in the same script and reports likely mismatches for manual review.
"""

from __future__ import annotations

import argparse
import csv
import json
import re
import xml.etree.ElementTree as ET
from dataclasses import asdict, dataclass
from pathlib import Path


CALL_RE = re.compile(
    r"\b(?P<receiver>cm|qm|em|player|pi)\.(?P<method>haveItem|gainItem)"
    r"\s*\(\s*(?P<item>\d+)\s*(?:,\s*(?P<amount>-?\d+))?"
)


@dataclass
class Call:
    file: str
    line: int
    receiver: str
    method: str
    item_id: int
    amount: int | None
    text: str


@dataclass
class Candidate:
    file: str
    item_id: int
    have_line: int
    have_amount: int
    gain_line: int | None
    gain_amount: int | None
    status: str
    have_text: str
    gain_text: str | None


@dataclass
class WzCandidate:
    quest_id: int
    item_id: int
    required: int
    removed: int | None
    status: str


def parse_calls(path: Path) -> list[Call]:
    calls: list[Call] = []
    for line_no, line in enumerate(path.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
        for match in CALL_RE.finditer(line):
            amount = match.group("amount")
            calls.append(Call(
                file=str(path),
                line=line_no,
                receiver=match.group("receiver"),
                method=match.group("method"),
                item_id=int(match.group("item")),
                amount=int(amount) if amount is not None else None,
                text=line.strip(),
            ))
    return calls


def analyze(path: Path, window: int) -> list[Candidate]:
    calls = parse_calls(path)
    result: list[Candidate] = []
    for have in calls:
        if have.method != "haveItem" or have.amount is None or have.amount <= 0:
            continue

        nearby_gains = [
            call for call in calls
            if call.method == "gainItem"
            and call.item_id == have.item_id
            and call.amount is not None
            and call.amount < 0
            and 0 <= call.line - have.line <= window
        ]
        all_gains = [
            call for call in calls
            if call.method == "gainItem"
            and call.item_id == have.item_id
            and call.amount is not None
            and call.amount < 0
        ]
        gains = nearby_gains or all_gains
        gain = min(gains, key=lambda call: abs(call.line - have.line)) if gains else None
        if gain is None:
            status = "no-nearby-removal"
        elif -gain.amount == have.amount:
            status = "matched"
        else:
            status = "mismatch"

        result.append(Candidate(
            file=str(path),
            item_id=have.item_id,
            have_line=have.line,
            have_amount=have.amount,
            gain_line=gain.line if gain else None,
            gain_amount=-gain.amount if gain else None,
            status=status,
            have_text=have.text,
            gain_text=gain.text if gain else None,
        ))
    return result


def wz_items(state: ET.Element | None) -> dict[int, int]:
    if state is None:
        return {}
    item_node = next((child for child in state if child.get("name") == "item"), None)
    if item_node is None:
        return {}
    result: dict[int, int] = {}
    for entry in item_node:
        item_id = next((child for child in entry if child.get("name") == "id"), None)
        count = next((child for child in entry if child.get("name") == "count"), None)
        if item_id is not None and count is not None:
            result[int(item_id.get("value", "0"))] = int(count.get("value", "0"))
    return result


def analyze_wz(root: Path) -> list[WzCandidate]:
    quest_wz = root / "wz" / "Quest.wz"
    check_path = quest_wz / "Check.img.xml"
    act_path = quest_wz / "Act.img.xml"
    if not check_path.exists() or not act_path.exists():
        return []

    check_root = ET.parse(check_path).getroot()
    act_root = ET.parse(act_path).getroot()
    acts = {int(quest.get("name")): quest for quest in act_root}
    result: list[WzCandidate] = []

    for quest in check_root:
        quest_id = int(quest.get("name"))
        complete = next((child for child in quest if child.get("name") == "1"), None)
        requirements = wz_items(complete)
        if not requirements:
            continue
        act_complete = acts.get(quest_id)
        act_state = next((child for child in act_complete if child.get("name") == "1"), None) if act_complete is not None else None
        removed_items = {
            item_id: -count
            for item_id, count in wz_items(act_state).items()
            if count < 0
        }
        for item_id, required in requirements.items():
            removed = removed_items.get(item_id)
            status = "matched" if removed == required else "mismatch" if removed is not None else "no-removal"
            result.append(WzCandidate(quest_id, item_id, required, removed, status))
    return result


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", type=Path, nargs="?", default=Path("."))
    parser.add_argument("--window", type=int, default=30, help="Maximum lines between check and removal")
    parser.add_argument("--json", type=Path, help="Write full report as JSON")
    parser.add_argument("--csv", type=Path, help="Write full report as CSV")
    parser.add_argument("--wz-json", type=Path, help="Write WZ report as JSON")
    args = parser.parse_args()

    roots = [args.root / "scripts" / "quest", args.root / "scripts" / "npc"]
    files = sorted(path for root in roots if root.exists() for path in root.rglob("*.js"))
    candidates = [candidate for path in files for candidate in analyze(path, args.window)]
    wz_candidates = analyze_wz(args.root)

    if args.json:
        args.json.write_text(json.dumps([asdict(item) for item in candidates], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    if args.csv:
        with args.csv.open("w", newline="", encoding="utf-8") as output:
            writer = csv.DictWriter(output, fieldnames=asdict(candidates[0]).keys() if candidates else ["file"])
            writer.writeheader()
            writer.writerows(asdict(item) for item in candidates)
    if args.wz_json:
        args.wz_json.write_text(json.dumps([asdict(item) for item in wz_candidates], ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    counts = {status: sum(item.status == status for item in candidates) for status in ("matched", "mismatch", "no-nearby-removal")}
    print(f"Scanned {len(files)} JavaScript files and {len(candidates)} haveItem calls.")
    print("Status counts:", ", ".join(f"{key}={value}" for key, value in counts.items()))
    wz_counts = {status: sum(item.status == status for item in wz_candidates) for status in ("matched", "mismatch", "no-removal")}
    print(f"Scanned {len(wz_candidates)} standard WZ item requirements.")
    print("WZ status counts:", ", ".join(f"{key}={value}" for key, value in wz_counts.items()))
    print()
    for item in wz_candidates:
        if item.status != "matched":
            print(f"WZ quest {item.quest_id}: item {item.item_id}: requires {item.required}, removes {item.removed}")
    for item in candidates:
        if item.status == "mismatch":
            print(f"{item.file}:{item.have_line}: item {item.item_id}: requires {item.have_amount}, removes {item.gain_amount}")
            print(f"  have: {item.have_text}")
            print(f"  gain: {item.gain_text}")


if __name__ == "__main__":
    main()
