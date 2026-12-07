# Mosiland Citizen Services — Design 03

A cinematic interstellar citizen-services identity verification portal using Java 17 / Spring Boot / Vaadin Flow identity portal. The `mosiland-design-03` branch has its own design, identity dashboard and local SVG artwork. The existing eSignet authorization, callback, PKCE, nonce, token exchange, consented UserInfo, claim configuration, session management and Java sign-in component are retained. The driving licence application UI is deliberately not exposed here.

## Local run
Use the existing registered client configuration and keys in .env and secrets/. Keep the callback at http://localhost:8080/api/auth/callback and connect the authorized identity-provider network. Run:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn clean spring-boot:run
```

Alternatively: `docker compose up --build -d`. Stop other portal instances on port 8080 first. Open http://localhost:8080. For simultaneous deployments, each portal needs its own configured origin and registered callback. Provider branding is configured separately in eSignet client registration.

## UI
PortalView, IdentityProfileView, WelcomeIntro and the reusable EsignetSignInButton are Java Flow components. The original 3-second per-tab welcome behavior is retained with a Mosiland design. CSS perspective, transforms, orbit animations, layered nebulae and original SVG planet and spacecraft illustrations create dimensional effects; they are not a real 3D engine or live space telemetry. Reduced-motion settings are respected. There is no React/TypeScript application; Vaadin builds the browser runtime and a dedicated visual-only Three.js module.

The profile displays only data returned with consent. The authenticated-session indicator reflects the completed eSignet flow, not an independent document or citizenship verification. No extra identity claims or fabricated identity data are added. The inherited local Health Services UserInfo mode and strict shared-deployment mode are unchanged. Existing login configuration is reused; do not commit credentials.

## Design archive
Design 01 is preserved on `mosiland-design-01` (commit 7ede305d9b5995cd593573e44055a2eb1d7bfc7e). Design 02 adds original shaded vector artwork, a layered planet/nebula, an alien ambassador, moving asteroid belt, starship, engine illumination and perspective depth. These are cinematic CSS/SVG simulations rather than photoreal rendered 3D or literal higher-dimensional graphics. Citizen services currently consists of authentication, consent and identity-profile review; no external services or eligibility determinations are added.

## Design 03 cinematic sequence
Five automatic eight-second chapters (40 seconds per loop): schematic eight-planet solar system, alien-piloted Earth orbit, asteroid/warp transit, ocean-world docking and energy transfer, and low-gravity researcher landing. Local SVG artwork and CSS animation; not photoreal video, actual 3D geometry, or scientifically scaled orbital mechanics. The animation never blocks sign-in. Reduced-motion users see a static solar system, and the post-consent loader uses the solar system only. Designs 01 and 02 remain on their own branches.

## Full-screen 3D rendering
The landing page uses one fixed viewport-wide scene rather than a side panel. A local Three.js WebGL custom element renders actual 3D geometry, procedural textures and five eight-second scenes. Java Vaadin remains responsible for all portal functionality; the browser module is visual only, with no identity data or auth calls. CSS/SVG remains the fallback if WebGL is unavailable; reduced-motion users see a static background. Loading and profile use a quieter static solar system. The scene is stylized real-time CGI, not photoreal film or literal 100D. The renderer releases resources when detached. No external artwork or runtime CDN is required.
