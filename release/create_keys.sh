#!/usr/bin/env bash
set -euo pipefail
umask 077
mkdir -p .secrets
if [[ -e .secrets/app.p12 || -e .secrets/manifest.pem ]]; then echo 'Keys already exist; do not replace them.'; exit 1; fi
keytool -genkeypair -storetype PKCS12 -keystore .secrets/app.p12 -alias doseone -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Dose One Lab'
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out .secrets/manifest.pem
openssl pkey -in .secrets/manifest.pem -pubout -outform DER | openssl base64 -A > .secrets/public.b64
openssl base64 -A -in .secrets/app.p12 > .secrets/app.b64
openssl base64 -A -in .secrets/manifest.pem > .secrets/manifest.b64
printf '\nKeys created in .secrets. Back up securely. Never upload this directory.\n'
