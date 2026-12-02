#!/usr/bin/env bash
# Run locally, never in CI. The private key is kept outside the repository.
set -euo pipefail
umask 077
repo="tdavor/100-Doors-Think-Different"
command -v gh >/dev/null && command -v keytool >/dev/null && command -v openssl >/dev/null
gh auth status
dir="$HOME/.local/share/thinkdifferent-signing"
mkdir -p "$dir"
key="$dir/doors-debug.jks"
passfile="$dir/password"
if [[ ! -e "$key" && ! -e "$passfile" ]]; then
    openssl rand -hex 24 > "$passfile"
    keytool -genkeypair -storetype PKCS12 -keystore "$key" -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Kutija Doors Test" -storepass:file "$passfile" -keypass:file "$passfile"
elif [[ ! -f "$key" || ! -f "$passfile" ]]; then
    echo "Incomplete signing backup. Restore both files before continuing." >&2; exit 1
fi
keytool -list -keystore "$key" -alias androiddebugkey -storepass:file "$passfile" >/dev/null
base64 -w0 "$key" | gh secret set DOORS_DEBUG_KEYSTORE_B64 -R "$repo"
gh secret set DOORS_DEBUG_KEYSTORE_PASSWORD -R "$repo" < "$passfile"
echo "Secrets configured. Securely back up $dir. Never commit these files."
echo "Re-run Android CI on main to publish the stable-signed APK."
