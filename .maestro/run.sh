#!/bin/zsh
# Runs every Maestro flow from a clean install state, in Spanish.
# Usage: .maestro/run.sh [flow ...]   (default: all flows in .maestro/)
#   iOS:  IOS_DEVICE=<simulator UDID> .maestro/run.sh   (build the Debug app with xcodebuild first, see CLAUDE.md)
# Each flow starts with app data cleared and the app language set to Spanish (es-PE), so results
# don't depend on the device's language or on what a previous flow changed.
APP=com.gondroid.subtrack
cd "${0:A:h}"
flows=(${@:-*.yaml})

if [[ -n $IOS_DEVICE ]]; then
  IOS_APP=(../iosApp/build/DerivedData/Build/Products/Debug-iphonesimulator/*.app(N))
  [[ -z $IOS_APP ]] && { echo "No Debug simulator build in iosApp/build/DerivedData"; exit 1; }
  device=(--device $IOS_DEVICE)
  reset() {
    xcrun simctl terminate $IOS_DEVICE $APP 2>/dev/null
    xcrun simctl uninstall $IOS_DEVICE $APP
    xcrun simctl install $IOS_DEVICE $IOS_APP[1]
    xcrun simctl spawn $IOS_DEVICE defaults write $APP AppleLanguages -array es-PE
    # Without this the simulator hides the on-screen keyboard and the flows cannot see what it covers
    xcrun simctl spawn $IOS_DEVICE defaults write com.apple.keyboard.preferences AutomaticMinimizationEnabled -bool false
  }
else
  device=(--device $(adb get-serialno))   # with a simulator also booted, Maestro could pick it
  reset() {
    adb shell pm clear $APP >/dev/null
    adb shell cmd locale set-app-locales $APP --locales es-PE
  }
fi

# Rules: no coordinates (false greens) and no hideKeyboard (a person has no such button)
if grep -nE "^[^#]*(point:|hideKeyboard)" *.yaml common/*.yaml; then
  echo "Flows must not use point: or hideKeyboard"; exit 1
fi

failed=0
for flow in $flows; do
  reset
  if maestro $device test "$flow" >/tmp/maestro_${flow:r}.log 2>&1; then
    echo "PASS  $flow"
  else
    echo "FAIL  $flow  (log: /tmp/maestro_${flow:r}.log)"
    failed=1
  fi
done
exit $failed
