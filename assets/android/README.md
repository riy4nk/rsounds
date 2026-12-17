# Android resource integration plan

These are specifications, not installed Android resources. The repository does not contain a Kotlin/Gradle app module yet.

Planned mapping: adaptive launcher icon in `mipmap-anydpi-v26`, foreground vector and background color layers, `values/colors.xml`, AnimatedVectorDrawable splash, widget pulse and progress drawables.

SVG files are source artwork, not automatically valid Android drawable resources. Convert to Android VectorDrawable XML or rasterize at build time. Adaptive icons need separate foreground/background layers and launcher-mask testing.

Integrate after the Android module and SDK levels are established, then build and test on a real device.
