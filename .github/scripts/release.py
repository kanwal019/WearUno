"""Plan the next stable release from Git history, or verify its Android metadata."""
import json
import os
from pathlib import Path
import re
import subprocess
import sys

NUMBER = r"(?:0|[1-9][0-9]*)"
TAG = re.compile(rf"v({NUMBER})\.({NUMBER})\.({NUMBER})")
HEADER = re.compile(r"([a-z]+)(?:\([^)]+\))?(!)?:\s+")


def git(*args):
    return subprocess.check_output(["git", *args], encoding="utf-8").strip()


def bump(message):
    header = HEADER.match(message)
    if (header and header[2]) or re.search(r"^BREAKING[ -]CHANGE:\s+\S", message, re.M):
        return 3
    kind = header[1] if header else None
    if kind == "feat" or message.startswith("✨"):
        return 2
    if kind in ("fix", "perf") or message.startswith(("🐛", "🚑")):
        return 1
    return 0


def plan():
    versions = sorted(tuple(map(int, match.groups()))
                      for tag in git("tag", "--list", "v*").splitlines()
                      if (match := TAG.fullmatch(tag)))
    if not versions:
        return "0.1.0", 1

    major, minor, patch = versions[-1]
    tag = f"v{major}.{minor}.{patch}"
    if git("rev-parse", f"{tag}^{{commit}}") == git("rev-parse", "HEAD"):
        # A retry after tagging can resume signing without allocating another code.
        return tag[1:], len(versions)
    if subprocess.call(["git", "merge-base", "--is-ancestor", tag, "HEAD"]):
        raise SystemExit(f"{tag} is outside this history. Refusing a stale release.")
    messages = git("log", "--no-merges", "--format=%B%x00", f"{tag}..HEAD")
    level = max(bump(m.strip()) for m in messages.split("\0"))
    if not level:
        return None
    if level == 3:
        return f"{major + 1}.0.0", len(versions) + 1
    if level == 2:
        return f"{major}.{minor + 1}.0", len(versions) + 1
    return f"{major}.{minor}.{patch + 1}", len(versions) + 1


def verify(version, code):
    path = Path("app/build/outputs/apk/release/output-metadata.json")
    build = json.loads(path.read_text(encoding="utf-8"))
    apk, = build["elements"]
    if (build["applicationId"] != "dev.wristroulette" or
            apk["versionName"] != version or apk["versionCode"] != int(code)):
        raise SystemExit("Built APK metadata does not match the planned release")


if __name__ == "__main__":
    if sys.argv[1:] == ["plan"]:
        result = plan()
        if result:
            version, code = result
            print(f"v{version} (versionCode {code})")
            if "GITHUB_OUTPUT" in os.environ:
                with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as out:
                    print(f"version={version}\ncode={code}", file=out)
        else:
            print("No release needed")
    elif len(sys.argv) == 4 and sys.argv[1] == "verify":
        verify(*sys.argv[2:])
    else:
        raise SystemExit("Usage: release.py plan | verify VERSION CODE")
