"""Validate the built APK metadata against the tag and previously tagged builds."""
import json
import re
import subprocess
import sys
from pathlib import Path


def git(*args):
    return subprocess.check_output(["git", *args], text=True).strip()


def require(condition, message):
    if not condition:
        raise SystemExit(message)


tag = sys.argv[1]
number = r"(?:0|[1-9][0-9]*)"
pattern = rf"v{number}\.{number}\.{number}"
require(re.fullmatch(pattern, tag), "Expected a stable vMAJOR.MINOR.PATCH tag")
require(git("rev-parse", f"refs/tags/{tag}^{{commit}}") == git("rev-parse", "HEAD"),
        "Tag does not point to the checked-out commit")
ancestry = subprocess.run(["git", "merge-base", "--is-ancestor", "HEAD", "origin/main"])
require(ancestry.returncode == 0, "Release commit must be on main")

metadata = Path("app/build/outputs/apk/release/output-metadata.json")
build = json.loads(metadata.read_text(encoding="utf-8"))
require(build["applicationId"] == "dev.wristroulette", "Unexpected application ID")
apk, = build["elements"]
require(tag == "v" + apk["versionName"], "Tag and APK versionName differ")
code = apk["versionCode"]
require(code > 0, "Expected a positive versionCode")
for previous in git("tag", "--list", "v*").splitlines():
    if previous == tag or not re.fullmatch(pattern, previous):
        continue
    gradle = git("show", f"refs/tags/{previous}:app/build.gradle")
    codes = re.findall(r"^\s*versionCode\s+([0-9]+)\s*$", gradle, re.MULTILINE)
    require(len(codes) == 1, f"Cannot establish versionCode for {previous}")
    require(code > int(codes[0]), f"versionCode must exceed {previous} ({codes[0]})")
print(f"Validated {tag} (versionCode {code})")
