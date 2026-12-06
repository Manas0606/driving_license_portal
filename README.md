# DriveNext — Java / Vaadin Flow
This branch preserves the Java-managed UI, CSS, racing video, editorial imagery, driver profile, forms and translations from java-vaadin-migration. No standalone custom browser JavaScript, React, TypeScript or eSignet browser SDK is used. The intro uses only a small Vaadin browser-storage expression. The reusable `EsignetSignInButton` is a Java Vaadin component, styled to resemble the official eSignet sign-in button with the existing local logo. It is an application-owned component, not the official MOSIP SDK or a published MOSIP plugin. It invokes the Java OIDC service through a server-side click listener; no authored browser JavaScript is used. Fonts are resolved through Fontsource at Vaadin build time. Native HTML autoplay and CSS motion replace the custom video and pointer-tilt adapter; these effects are not identical to the removed script.

## Local startup (Windows CMD)
Use JDK 17 (or later), Maven 3.9+, the existing .env and registered private JWK. For a new checkout copy .env.example to .env and configure your registered client and secrets. Connect the authorized MOSIP VPN. Do not commit credentials.
```cmd
mvn clean test
mvn spring-boot:run
```
Open http://localhost:8080. The registered callback stays http://localhost:8080/api/auth/callback. Use that exact origin, not 127.0.0.1 unless separately registered. Health: /api/health. Build the deployment JAR with mvn -Pproduction clean package and run java -jar target/drivenext-1.0.0-SNAPSHOT.jar.

Vaadin internally generates package.json, npm dependencies, TypeScript/Vite configuration and its browser bundle. These are ignored generated tooling, not authored application logic. The build requires Maven Central and npm registry connectivity. CI builds with Maven and regenerates the dependency manifest; no frozen npm lock is enforced on this branch. The packaged application runs on Java.

## Authentication
Java creates and saves a one-use PKCE/state/nonce transaction, performs the authorization redirect (including optional PAR), validates the callback and rotates the servlet session ID before redirecting to /userprofile. A Vaadin server poll completes the token exchange, validates ID token and UserInfo subject, stores consented profile and renders the dashboard. The existing reference branch's local Health Services UserInfo compatibility is retained: local loopback mode decodes a signed UserInfo JWT received directly over authenticated HTTPS without independently verifying its signature; shared deployments must use strict mode and configured trusted keys. No ID token or subject validation is bypassed. Set ESIGNET_USERINFO_MODE=strict to require independent signature verification on localhost too. Safe stage-specific diagnostics appear on the error screen and server logs; no token/key/PII logging.

## Assets
The original cinematic Welcome to MOSIP Experience Center overlay is restored as a Java Vaadin component. It automatically fades out after three seconds, offers Skip intro, and appears once per fresh browser tab on the landing page. Browser sessionStorage preserves the marker through refresh, language changes, consent and sign-out; it is not tied to the shared HTTP session. A duplicated/restored tab may inherit the marker, depending on browser behavior. A minimal Vaadin executeJs call reads/writes the non-sensitive marker; all UI construction, event handling and authentication remain Java. Reduced-motion users and browsers that block sessionStorage bypass the intro.

Original reference CSS, video, logos, locales and DriverProfileView retained. The optional approved racing-signin-loop.mp4 and racing-signin-poster.webp are not tracked in the reference branch; copy your existing approved local media pack into src/main/resources/META-INF/resources/media/ if needed. No replacement artwork is introduced. No pixel-identical or live eSignet claim is made without browser testing.

## Structure
Java code: io.drivenext config/controller/security/service/ui. Root profile-config.json remains the editable claim configuration. CSS, media and translations are under META-INF/resources; frontend/vaadin-overrides.css styles native components. All licence requests are temporary demo records.
