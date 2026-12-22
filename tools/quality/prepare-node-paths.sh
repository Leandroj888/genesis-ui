#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
if [ -L node_modules ]; then
  if [ "$(readlink node_modules)" != 'typescript/node_modules' ]; then
    echo 'Vínculo node_modules inesperado; preparação interrompida.' >&2
    exit 1
  fi
elif [ -e node_modules ]; then
  echo 'node_modules já existe e não é o vínculo esperado; preparação interrompida.' >&2
  exit 1
else
  ln -s typescript/node_modules node_modules
fi
