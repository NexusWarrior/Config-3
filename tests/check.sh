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

"$uvm" assemble examples/copy.json "$tmp/copy.bin"
"$uvm" run "$tmp/copy.bin" "$tmp/copy.xml" 288 290
cat > "$tmp/expected.xml" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<memory>
  <cell address="288">37</cell>
  <cell address="289">0</cell>
  <cell address="290">1025</cell>
</memory>
XML
diff -u "$tmp/expected.xml" "$tmp/copy.xml"

"$uvm" run "$tmp/copy.bin" "$tmp/code.xml" 0 1
grep -F '  <cell address="0">181</cell>' "$tmp/code.xml"
grep -F '  <cell address="1">4</cell>' "$tmp/code.xml"

printf '\025' > "$tmp/truncated.bin"
if "$uvm" run "$tmp/truncated.bin" "$tmp/truncated.xml" 0 0 > "$tmp/truncated.log" 2>&1; then
    echo "УВМ приняла неполную команду" >&2
    exit 1
fi
grep -q 'Неполная команда CONST' "$tmp/truncated.log"

"$uvm" assemble examples/xor.json "$tmp/xor.bin"
"$uvm" run "$tmp/xor.bin" "$tmp/xor.xml" 352 355
grep -Fq '  <cell address="355">102</cell>' "$tmp/xor.xml"

echo "Проверки пройдены"
