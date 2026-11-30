#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

gradle --quiet installDist
uvm=build/install/uvm/bin/uvm

cat > "$tmp/expected" <<'BYTES'
Размер двоичного файла: 37 байт
0x95, 0x52, 0x0D, 0x01, 0x00, 0x00
0xEE, 0x59, 0x00, 0x00, 0xF0, 0x00, 0x00, 0x00, 0x00
0xA1, 0x62, 0x88, 0x0D, 0x00, 0x00, 0xF1, 0x00, 0x00, 0x00
0x20, 0x1A, 0x00, 0x00, 0x40, 0x1E, 0x00, 0x00, 0x40, 0x01, 0x00, 0x00
BYTES

"$uvm" assemble examples/spec.json "$tmp/spec.bin" --test > "$tmp/actual"
diff -u "$tmp/expected" "$tmp/actual"
expected_hex=95520d010000ee590000f000000000a162880d0000f1000000201a0000401e000040010000
actual_hex="$(od -An -v -tx1 "$tmp/spec.bin" | tr -d '[:space:]')"
test "$actual_hex" = "$expected_hex"

printf '%s\n' '[{"op":"CONST","B":2048,"C":0}]' > "$tmp/invalid.json"
if "$uvm" assemble "$tmp/invalid.json" "$tmp/invalid.bin" > "$tmp/invalid.log" 2>&1; then
    echo "Ассемблер принял константу за пределами поля B" >&2
    exit 1
fi

echo "Проверки пройдены"
