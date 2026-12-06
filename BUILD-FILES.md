# Java / Vaadin build-file audit

Applies to the `java-vaadin-migration` branch: Java 21, Spring Boot 3.5.8, Vaadin 24.8.12. These findings are specific to this version and project, not every Vaadin release.

## Files to keep in Git

| Files | Why |
| --- | --- |
| `pom.xml`, Java source and tests | Maven build, server UI, security and business logic. |
| `package.json`, `package-lock.json` | Vaadin browser dependencies and their exact resolved versions. Required for the lockfile-enforcing CI build. These are build inputs, not an Express server or React application. |
| `tsconfig.json`, `types.d.ts` | Vaadin compiler configuration and module declarations. Regenerated from Vaadin 24 rather than retaining the stale earlier Vaadin 25 config. No handwritten TypeScript application is added. |
| `vite.config.ts`, when generated | Vaadin's small build entry configuration, delegating to `vite.generated.ts`. Keep customizations here; never edit the generated delegate. |
| `frontend/browser-bridge.js` | Official eSignet SDK imports and Java callbacks; video lifecycle and card tilt. Used by `PortalView` through `@JsModule`. |
| `frontend/vaadin-overrides.css` | Flow component styling, used through `@CssImport`. |
| Resource CSS, media, images, locales and profile-config.json | Existing appearance, language support and configurable consented claims. |
| CI, Docker, Compose and example configuration | Build, deployment and setup. The final runtime image contains the JAR and Java runtime, not Node. |

## Files to keep out of Git

`node_modules/`, `target/`, `frontend/generated/`, `src/main/frontend/generated/`, `vite.generated.ts`, Vaadin task locks, compiler configuration backups, development bundles and local caches are reproducible outputs. Unmodified generated `frontend/index.html` and `src/main/bundles/` remain ignored here: CI deliberately builds from source and the committed npm lockfile rather than relying on a prebuilt binary bundle. Vaadin 24 permits ignoring uncustomized index/compiler configuration; we choose to track compiler configuration for clarity and reviewability. If customizing the HTML shell later, track it too.

`.env` and `secrets/` are private local configuration, not obsolete Node files. Never delete them during frontend cleanup or commit private keys.

## Removed / absent

The old Express service, React/JSX UI, browser session/business logic, Node test suite, Node key generator, standalone application Vite configuration, duplicate root public folder, and old dist output are not part of this branch. The welcome/skip-intro code has also been removed. There are no npm start/dev scripts running an application backend.

## Build behavior

The original UI uses the official MOSIP browser SDK and npm-distributed fonts. Java annotations (`@NpmPackage`) supply these dependencies. Vaadin also needs browser web components, even when every screen and event handler is written in Java. Therefore npm/Vite build tooling cannot simply be deleted. React routing is disabled in Maven and runtime; framework-generated build presets or transitive tool dependencies mentioning React are not handwritten React application code and should not be manually stripped from Vaadin output.

`cleanFrontendFiles=false` preserves generated manifests after a production build so they can be reviewed and tracked. A normal `mvn clean` removes Maven target output, not committed package files.

- Developer build / intentional lock update: `mvn clean verify -Pproduction`.
- Locked CI / Docker build: `mvn clean verify "-Pproduction,ci"`.
- When verifying the bundler itself, add `-Dvaadin.force.production.build=true` so cached production bundles do not skip npm/Vite.
- Run the completed JAR with Java only. Node/npm, package files, TypeScript configuration and node_modules are not required alongside the deployed JAR.

## Primary research

- [Vaadin 24 source control](https://vaadin.com/docs/v24/flow/configuration/source-control): distinguishes manifests/lockfiles from generated dependencies and permits ignoring uncustomized compiler configuration.
- [Vaadin 24 Maven parameters](https://vaadin.com/docs/v24/flow/configuration/maven): `ciBuild` runs npm ci, rejects inconsistent lockfiles, and specifies frontend/generated locations.
- [Vaadin 24 production build](https://vaadin.com/docs/v24/flow/production/production-build): React switch, frontend generation, automatic cleanup and bundling.
- The installed `vaadin-maven-plugin-24.8.12.jar` plugin descriptor was inspected directly to confirm `ciBuild`, `cleanFrontendFiles` and `vaadin.force.production.build` are supported by the exact project version.

## Validation

The production build and the forced production CI build passed with 24 Java tests. The latter executed a fresh npm ci installation after invalidating Vaadin's cache marker. Both package files remained byte-for-byte unchanged through the locked build. No browser was opened.

