# Known limitations

## Updating turns accessibility off (if installed from a file)

An app installed from a downloaded file is "restricted" on Android 13 and newer: every install switches
its accessibility service off, and you must switch it back on by hand (**Settings > Accessibility > Fan**).

**Fix: install and update Fan through AppHub.** AppHub installs through a `PackageInstaller` session, the
way an app store does, and accessibility then stays on across updates. Confirmed on a Pixel 5 (Android 14).

**Switching it back on from the app does not work**, even with the adb permission and an update receiver.
With `WRITE_SECURE_SETTINGS` granted over adb, the write returns success and the system reverts it within
milliseconds, however often it is retried (also at app start). Do not add the permission, a receiver,
retries or a warning about it.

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
