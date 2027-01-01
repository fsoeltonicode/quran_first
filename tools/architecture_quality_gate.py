#!/usr/bin/env python3
"""Static dependency-direction checks for Quran First's layered architecture."""

from pathlib import Path
import re
import sys

SOURCE_ROOT = Path("app/src/main/java")
RULES = {
    "domain": [
        r"^import android\\.",
        r"^import androidx\\.(?!annotation\\.)",
        r"^import dev\\.tilawa\\.",
        r"^import (?:androidx\\.room|okhttp3|retrofit2)\\.",
    ],
    "application": [
        r"^import android\\.",
        r"^import androidx\\.(?:compose|room|activity|appcompat)\\.",
        r"^import com\\.agasmus\\.quranfirst\\.(?:data|platform\\.android)\\.",
        r"^import dev\\.tilawa\\.",
    ],
    "presentation": [
        r"^import com\\.agasmus\\.quranfirst\\.(?:data|platform\\.android)\\.",
        r"^import android\\.(?:app|content|provider|view|appops)\\.",
        r"^import androidx\\.(?:room|work|service)\\.",
        r"^import dev\\.tilawa\\.",
    ],
    "data": [
        r"^import com\\.agasmus\\.quranfirst\\.(?:presentation|application)\\.",
        r"^import dev\\.tilawa\\.",
    ],
}

def layer_for(path: Path) -> str | None:
    parts = path.parts
    if "domain" in parts:
        return "domain"
    if "application" in parts:
        return "application"
    if "presentation" in parts:
        return "presentation"
    if "data" in parts:
        return "data"
    return None

def main() -> int:
    violations: list[str] = []
    if not SOURCE_ROOT.exists():
        print(f"Source root not found: {SOURCE_ROOT}", file=sys.stderr)
        return 2

    for path in sorted(SOURCE_ROOT.rglob("*.kt")):
        layer = layer_for(path)
        if layer is None:
            continue
        patterns = [re.compile(pattern) for pattern in RULES[layer]]
        for line_number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            stripped = line.strip()
            if not stripped.startswith("import "):
                continue
            if any(pattern.search(stripped) for pattern in patterns):
                violations.append(f"{path}:{line_number}: forbidden {layer} dependency: {stripped}")

    if violations:
        print("Architecture quality gate FAILED:")
        print("\\n".join(violations))
        return 1

    print("Architecture quality gate PASSED: no forbidden inward-layer dependencies found.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
