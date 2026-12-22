#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
python3 tools/quality/test-node-paths.py
sh java/mvnw -f java/pom.xml -B -ntp clean verify
node tools/security/java-audit.mjs
npm --prefix typescript run verify
npm --prefix typescript run verify:reports
npm --prefix typescript run e2e
