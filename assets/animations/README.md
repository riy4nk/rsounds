# RSOUNDS animation plan

Prefer native Android animation APIs over animated raster files.

| Animation | Implementation | Reduced-motion fallback |
|---|---|---|
| Splash mark reveal | AnimatedVectorDrawable | Static mark |
| Equalizer bars | Compose animation or AnimatedVectorDrawable | Fixed bars |
| Mini-player progress | ProgressBar/Compose Canvas | Static progress |
| Recognition pulse | AnimatedVectorDrawable | Static icon |
| Download progress | Determinate progress indicator | Text percentage |
| Loading shimmer | Compose animation | Static placeholder |

Motion should be short, purposeful, battery-conscious and simplified when reduced motion is requested. Nothing here is wired into an app yet.
