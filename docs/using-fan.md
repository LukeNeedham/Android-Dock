# Using Fan

Everything starts from the **trigger**, a small strip in a corner of the screen, drawn above the
navigation bar. By default it is a faint translucent white box in the bottom-right corner.

## The fan

**Tap** the trigger. A quarter circle opens from the corner, with the icons of your recently used
apps along its rings. The most recent apps are nearest the corner.

- **Tap an app** to switch to it.
- **Tap empty space** or the trigger again to close.
- **Long press an app** to open its App Info page, where it can be force stopped.
- The ring in the very corner (the "corner ring") holds just the app you are in now. It is blank
  on the home screen.

Closing the fan also removes its own task, so Fan never appears in the system task switcher.

## Double tap: previous app

Tap the trigger twice quickly to switch straight to the app you used before the current one,
without opening the fan.

## Actions mode

**Long press** the trigger. The fan opens with the same layout and colours, but its icons are
actions:

| Action | Notes |
|---|---|
| Back, Home, Recents | Done through the accessibility service, as if you pressed the system buttons |
| Fan settings | Opens Fan's own settings |
| System settings | Opens Android Settings |
| Screenshot | Android 9 and newer |
| Power menu | Opens the system power menu |
| Flashlight | Toggles the torch |

The fan closes first, then the action runs a moment later, so it acts on whatever was underneath.

## Navigation bar

Switch on **Navigation bar** in Fan's settings to cover the system's 3-button navigation bar with Fan's
own bar: a **Home** button, a button for the **fan**, and a scrolling row of your recent apps (the app you are in
first, on a faint plate). Tap an app to switch to it. **Long press Home** to open the system task switcher.

It only appears in portrait, with 3-button navigation (not gesture navigation). The trigger stays on top
of the bar, so move or shrink it in the trigger settings if it covers a button. The bar is the same list as
the fan, so hidden apps and the app order setting apply to it too.

## Which apps are listed

Android does not give ordinary apps the list of running apps. Fan builds it from the system's
**usage events** over the last 24 hours (this is why usage access is needed):

- An app counts as open from when it is used until the system reports its activities destroyed,
  so apps you swipe away in the system recents drop off the list (Android 10 and newer).
- Launchers (home screens) are never listed. If a launcher is on screen, there is no current app.
- Apps you hide in settings never appear, and double tap never switches to them.
- Fan's own screens are left out, except Fan's settings while they are open.
- The number of apps shown is however many the rings hold.
- **App order** (main settings page) is either **Most recently used** (the default) or **Most used in past
  week**, which orders apps by foreground time over the last 7 days and lists only apps with a launcher icon.
