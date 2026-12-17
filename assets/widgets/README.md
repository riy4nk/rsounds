# RSOUNDS widget plan

Planned Android widgets, subject to implementation and device testing:
- Compact player: cover, title/artist, previous, play/pause, next.
- Expanded player: progress, shuffle, repeat and queue shortcut.
- Recognition shortcut: microphone action and pulse state.
- Optional library shortcut.

Legacy AppWidget layouts need RemoteViews-compatible views. Do not assume regular Compose UI components can be used inside legacy AppWidget layouts.
