#!/usr/bin/env bash
# Run from the repository root after a successful :app:bundleRelease.
set -euo pipefail
keydir=${GOOD_MORNING_ALARM_UPLOAD_DIR:-"$HOME/.android/online.ramprasad.goodmorningalarm"}
source_bundle=app/build/outputs/bundle/release/app-release.aab
output=app/build/outputs/bundle/production
mkdir -p "$output"
temp=$(mktemp "$output/signing.XXXXXX")
trap 'rm -f "$temp"' EXIT
jarsigner -keystore "$keydir/upload.p12" -storepass:file "$keydir/upload.password" \
  -signedjar "$temp" "$source_bundle" upload
jarsigner -verify -strict -keystore "$keydir/upload.p12" \
  -storepass:file "$keydir/upload.password" "$temp" upload
mv "$temp" "$output/GoodMorningAlarm.aab"
shasum -a 256 "$output/GoodMorningAlarm.aab"
