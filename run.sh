#!/bin/sh
set -eu

cd "$(dirname "$0")"
gradle --quiet installDist
exec build/install/uvm/bin/uvm "$@"
