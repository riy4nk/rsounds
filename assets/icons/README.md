# RSOUNDS icon library

Initial icons use a consistent 24×24 outline style. Use violet as the active state color and neutral light/dark colors from the branding palette for inactive states. Keep icons decorative; accessible labels belong to Android UI controls.

## Inventory
- Player: play, pause, skip previous/next, shuffle, repeat/repeat-one, volume/mute, queue, favorite.
- Navigation: home, search, back, more, settings.
- Library: download, album, artist, playlist, folder.
- Features: equalizer, lyrics, cast, timer, recognition, cloud download, import, podcast.

SVG is the editable source format. Convert/adapt to Android VectorDrawable XML when wiring the Kotlin UI; do not assume raw SVG can be placed directly in `res/drawable`.
