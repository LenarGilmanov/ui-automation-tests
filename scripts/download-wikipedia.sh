#!/usr/bin/env bash
set -euo pipefail
url='https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50563-r-2025-12-11.apk'
expected='d24ffda45c00c26907e78be5dbab7d7511b3159a58c0038311b2e6545faa866e'
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
file="$root/src/test/resources/apps/wikipedia.apk"
mkdir -p "$(dirname "$file")"
checksum() {
  if command -v sha256sum >/dev/null 2>&1; then sha256sum "$1" | awk '{print $1}';
  else shasum -a 256 "$1" | awk '{print $1}'; fi
}
if [[ -f "$file" ]]; then
  if [[ "$(checksum "$file")" == "$expected" ]]; then echo "APK already verified: $file"; exit 0; fi
  echo "A different APK already exists. Move it before downloading the pinned version: $file" >&2
  exit 1
fi
tmp="$file.part"
trap 'rm -f -- "$tmp"' EXIT
curl --fail --location --show-error --silent "$url" --output "$tmp"
[[ "$(checksum "$tmp")" == "$expected" ]] || { echo 'APK SHA-256 mismatch.' >&2; exit 1; }
mv -- "$tmp" "$file"
echo "Verified Wikipedia APK: $file"
