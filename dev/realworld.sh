#!/bin/sh
# Films the user's own iron vein in a fresh copy of their world: dev/realworld.sh <x_y_z of the ore> [extra mt.py args]
R="$(cd "$(dirname "$0")/../../.." && pwd)"; AT="$1"; shift
W="$R/tools/ModTest/.work/Veinminer/26.4-fabric-Mod Test@$AT/game/saves"
rm -rf "$W/Mod Test"; mkdir -p "$W"
cp -r "$HOME/.local/share/ModrinthApp/profiles/Fabric 26.3/saves/Mod Test" "$W/"
cd "$R" && python3 tools/ModTest/mt.py mods/Veinminer run 26.4 fabric --scenes realworld --plain --no-retry --var "world=Mod Test@$AT" "$@"
