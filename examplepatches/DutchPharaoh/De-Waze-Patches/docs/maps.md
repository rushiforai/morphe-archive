# Google Maps: how the globe works

Developer notes, back to [README](../README.md). Checked against 26.47.00.1022347503, arm64-v8a. The patch finds everything by structure and stops with an error when something no longer matches. Logs: `adb logcat -s MapsGlobe`.

**The map.** The new renderer (GeoXP, in `libgoogle3.so`) has a globe ("ECEF") mode that server-side flags keep off. The patch:

- turns on the new renderer and lets it make globe tiles (`MapCoreConfig` field 1.44);
- hooks the method every camera change goes through. `Globe.mode()` picks the globe below zoom 4.0 and the flat map above 4.4, and always the flat map with terrain or satellite on, and on displays other than the phone's own (Android Auto);
- changes two instructions in `libgoogle3.so`. For its globe the renderer puts the camera at half the distance that belongs to a zoom, so the ball is twice as large as it should be. Correcting the distance, and not the zoom, keeps the country names, which depend on the zoom;
- adds to the zoom near the switch (`GlobeCamera.stretch()`), because a flat map is stretched away from the equator and places should keep their size.

**The transition** (`Fade.java`). When the renderer changes mode it draws the old map with the new zoom for about 0.4 s, which shows as a jump. So first a picture of the map is taken (`PixelCopy`) and put on top; only then the mode changes. The picture moves along with the camera and then fades. Zooming out makes it smaller than the screen, so it is mirrored past its edges. Maps moves the camera on the renderer's thread, not on the main thread.

**Satellite** (`SatelliteGlobe.java`). Google's globe cannot bend satellite pictures, so a `GLSurfaceView` right above the map draws a globe of its own, from the same camera. It takes no touches: these go to the map below. Its pictures (`Tiles.java`) are in `assets/globe.webp`, which is not one picture but 5460 of them with an index; the name keeps it from being compressed, so that it can be read in place. Borders and labels are in `World.java`.

**The container.** Both the satellite globe and the picture for the transition sit next to the map in `MapViewContainer`. Maps throws an `IllegalStateException` on a change of screen (the search bar, a tap on a place) when that holds more than the map, so the patch leaves these views out of the count (`Globe.children()`).

**Data**

- `patches/src/main/resources/maps/globe.pack`: made by [maps/pictures.py](maps/pictures.py) from NASA's Blue Marble, as tiles in the npm package `@freetiler/nasa-bluemarble`.
- `World.java`: made by [maps/borders.py](maps/borders.py) from Natural Earth.
