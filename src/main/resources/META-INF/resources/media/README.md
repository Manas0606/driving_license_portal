# Cinematic media sources

- `racing.mp4`, `racing-poster.jpg`: WeStarMoney Rec, Racing Car on Race Track, Pexels. 1920 x 1080, 24 fps, approximately 28 seconds. https://www.pexels.com/video/racing-car-on-race-track-10739357/
  License: https://www.pexels.com/license/ (website use and modification allowed).
- `automotive.jpg`: Unsplash automotive photograph, source https://images.unsplash.com/photo-1492144534655-ae79c964c9d7 . Downloaded at 2560 pixels wide. License: https://unsplash.com/license
- Google Fonts Barlow Condensed and Space Grotesk are bundled through Fontsource with their package licenses.

Footage is real motorsport footage. The website does not claim IMAX certification or native 4K video. Images, video, fonts, and poster fallbacks are served locally under the existing content-security policy.

The original welcome overlay and Skip intro control are restored using Java Vaadin and CSS. It ends after three seconds, once per fresh browser tab using sessionStorage, not once per HTTP session. Reduced-motion users bypass it. Reduced-motion CSS displays the poster instead of the video. Playback uses native HTML autoplay with no visible pause control; hidden-tab pausing is browser-managed. Blocked autoplay retains the poster.

## Approved sign-in artwork (local asset pack)

The callback loading screen uses the user-approved original black/lime racing illustration, not the existing Pexels racing clip. Its header and baked-in labels were excluded so the portal renders real accessible HTML text. The six-second silent clip is a 1920 x 960, 30 fps camera-motion animation derived from the 1672 x 837 source artwork, with animated track reflections added in CSS, not native 4K/IMAX, real motorsport footage or a real-time 3D model. Install the supplied local media pack by extracting it at the repository root (preserving paths). Required files:

- `src/main/resources/META-INF/resources/media/racing-signin-loop.mp4`
- `src/main/resources/META-INF/resources/media/racing-signin-poster.webp`

If the clip fails to play, the same artwork remains as the static poster. No substitute stock footage is used on this screen. The existing homepage racing assets remain unchanged. The loader disappears as soon as the real callback completes; the animated streak is indeterminate, not a fabricated completion percentage. No authentication changes are needed. The pack is separate from the code commit because binary file upload is not available in this editing workflow; install it before building and commit both assets locally if they should be available to other checkouts.
