#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

gradle --quiet installDist
uvm=build/install/uvm/bin/uvm

cat > "$tmp/expected" <<'FIELDS'
A=21, B=660, C=269
A=14, B=719, C=30
A=1, B=789, C=866, D=241
A=0, B=209, C=968, D=160
FIELDS

"$uvm" assemble examples/spec.json "$tmp/spec.bin" --test > "$tmp/actual"
diff -u "$tmp/expected" "$tmp/actual"
test ! -e "$tmp/spec.bin"

printf '%s\n' '[{"op":"CONST","B":2048,"C":0}]' > "$tmp/invalid.json"
if "$uvm" assemble "$tmp/invalid.json" "$tmp/invalid.bin" > "$tmp/invalid.log" 2>&1; then
    echo "Ассемблер принял константу за пределами поля B" >&2
    exit 1
fi

echo "Проверки пройдены"
