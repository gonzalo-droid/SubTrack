#!/bin/zsh
# Visual review before a TestFlight build. For each simulator: contact sheets of every screen (normal and
# large text) and videos of the transitions, in build/visual-audit/. Compare with docs/auditorias by eye.
# Usage: .maestro/visual/audit.sh <simulator UDID> [...]   (Debug app built first; needs ffmpeg)
APP=com.gondroid.subtrack
cd "${0:A:h}"
ROOT=${PWD:h:h}
BUILD=($ROOT/iosApp/build/DerivedData/Build/Products/Debug-iphonesimulator/*.app(N))
[[ -z $BUILD ]] && { echo "No Debug simulator build"; exit 1; }
failed=0
for U in $@; do
  for size in large accessibility-large; do
    OUT=$ROOT/build/visual-audit/$U/$size; mkdir -p $OUT
    xcrun simctl ui $U content_size $size
    for flow in onboarding tour; do
      xcrun simctl terminate $U $APP 2>/dev/null
      xcrun simctl uninstall $U $APP
      xcrun simctl install $U $BUILD[1]
      xcrun simctl spawn $U defaults write $APP AppleLanguages -array es-PE
      xcrun simctl spawn $U defaults write com.apple.keyboard.preferences AutomaticMinimizationEnabled -bool false
      xcrun simctl io $U recordVideo --codec h264 --force $OUT/$flow.mov >/dev/null 2>&1 & rec=$!
      if maestro --device $U test -e OUT=$OUT $flow.yaml > $OUT/$flow.log 2>&1; then echo "PASS  $size $flow"; else echo "FAIL  $size $flow ($OUT/$flow.log)"; failed=1; fi
      kill -INT $rec; wait $rec 2>/dev/null
    done
    shots=($OUT/*.png(N)); inputs=(); n=0
    for s in ${shots:#*/sheet.png}; do inputs+=(-i $s); (( n++ )); done
    (( n > 1 )) && ffmpeg -loglevel error -y $inputs -filter_complex "$(for ((i=0;i<n;i++)); do echo -n "[$i]scale=-1:620[v$i];"; done)$(for ((i=0;i<n;i++)); do echo -n "[v$i]"; done)hstack=inputs=$n" $OUT/sheet.png
  done
  xcrun simctl ui $U content_size large
done
exit $failed
