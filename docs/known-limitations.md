# Known limitations

## Updating turns accessibility off (if installed from a file)

On Android 13+ an app installed from a file is "restricted", and every install switches its accessibility service off
(**Settings > Accessibility > Fan**). Install and update through AppHub, which installs the way an app store does, and accessibility stays on.
Switching it back on from the app does not work, even with the adb permission and a receiver. Full explanation and what was tried:
[accessibility.md in ci-workflows](https://github.com/LukeNeedham/ci-workflows/blob/main/docs/accessibility.md).

## Android versions

- Minimum is Android 6.0 (API 23). Not tested below the versions the author has devices for.
- Below Android 10 the system does not report when an app's activities are destroyed, so apps
  swiped away in the system recents stay listed in the fan.
- Below Android 9 there is no Screenshot action.

## The recents list is a best guess

Android gives ordinary apps no list of running apps, so Fan infers it from usage events (see
[Using Fan](using-fan.md#which-apps-are-listed)). Unusual cases such as picture-in-picture,
multi-window, or a system dialog resuming can make it briefly wrong. Thumbnails are not available.

## Gesture navigation

The system's bottom swipe-up gesture cannot be excluded from the trigger by an app. In a bottom
corner, raise the trigger clear of that strip; see [Setup](setup.md#gesture-navigation).

## Distribution

Google Play restricts the accessibility API, so Fan is sideloaded from GitHub releases.

## Restricted settings

On Android 13 and newer, a sideloaded app's accessibility service can be greyed out until you allow
restricted settings in its App Info page. See [Setup](setup.md#2-accessibility-service).
