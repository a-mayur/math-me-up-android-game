#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Fails if the built APK requests or declares any permission. Usage: check-no-permissions.sh <apk>
set -euo pipefail
apk="${1:?usage: $0 <apk>}"
aapt2="$(ls -d "${ANDROID_HOME:?ANDROID_HOME not set}"/build-tools/*/aapt2 | sort -V | tail -1)"
out="$("$aapt2" dump permissions "$apk")"
if grep -E '^(uses-)?permission' <<<"$out"; then
  echo "ERROR: $apk has permissions (listed above). Math Me Up must have none." >&2
  exit 1
fi
echo "OK: $apk has no permissions."
