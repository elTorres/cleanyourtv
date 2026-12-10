---
name: "abrir-seguir-viendo-en-nuvio"
description: "Las entradas de Trakt de Seguir viendo se abren en Nuvio o en Stremio, a elegir, y Kodi deja de ser un destino"
created_at: "2026-12-10T18:10:52Z"

created_by:
  tool: "Claude Code"
  model:
    name: "Claude Opus"
    version: "5.5"
    reasoning_effort: "low"

implemented_by:
  tool: "Claude Code"
  model:
    name: "Claude Opus"
    version: "5.5"
    reasoning_effort: "low"
last_implementation_at: "2026-12-10T18:57:45Z"
---

# Abrir Seguir viendo en Nuvio

## Objetivo

Que OK sobre una entrada de Trakt en "Seguir viendo" abra Nuvio en la ficha de esa serie o película, o Stremio en ese episodio o película si la persona lo elige. "Abrir en" alterna entre Nuvio, que pasa a ser el destino por defecto, y Stremio; Kodi deja de ser un destino. Las entradas de Movistar Plus no cambian.

## Decisiones

- Los destinos son Nuvio y Stremio, y Nuvio es el destino por defecto (elegido por el usuario). Kodi se elimina, en lugar de mantenerse como tercer destino.
- La elección guardada se respeta: quien eligió Stremio en "Abrir en" sigue en Stremio. Quien no tocó "Abrir en" no tiene nada guardado y pasa a Nuvio. La elección guardada `org.xbmc.kodi` y las entradas ya publicadas con `S.target=org.xbmc.kodi` se tratan como el destino por defecto en `Trampoline.targetOrDefault`, que ya usan `Settings.targetPackage` y `TrampolineActivity`. No se reescriben las preferencias: la siguiente sincronización publica las entradas con el destino nuevo.
- La app de destino Nuvio es NuvioTV (`NuvioMedia/NuvioTV`), cuyo paquete es `com.nuvio.tv` en la edición de GitHub y `com.nuvio.app` en la de Google Play. Se guarda siempre `com.nuvio.tv` como destino y el trampolín abre la edición instalada, prefiriendo la de GitHub cuando están las dos, en lugar de ofrecer dos destinos "Nuvio" en "Abrir en".
- Los enlaces de Nuvio son los que NuvioTV documenta en `DeepLinkParser` y prueba en `DeepLinkParserTest`: `nuvio://series/<imdb>` y `nuvio://movie/<imdb>`, y sin IMDb `nuvio://tmdb/series/<tmdb>` y `nuvio://tmdb/movie/<tmdb>`. Abren la ficha (`Screen.Detail`), no el episodio. Se descartan los extras internos `contentId`, `videoId`, `season` y `episode` con `launchMode=stream`, que llevarían al selector de fuentes del episodio: son la interfaz de su propio canal de TV, sin documentar, y pueden cambiar sin aviso. Nuvio sincroniza con Trakt, así que su ficha ya marca el episodio por el que se va.
- Stremio conserva su enlace actual al episodio o la película (`stremio:///detail/series/<imdb>/<imdb>:T:E` y `stremio:///detail/movie/<imdb>`), y sin IMDb abre la app. Nuvio no puede usar ese enlace: registra el esquema `stremio`, pero solo lo acepta para instalar add-ons y descarta los enlaces de ficha.
- El enlace se elige según el destino en un único punto, `OpenLinks`, que usan `TraktPlayback` y `TraktProgress`, en lugar de que cada parser decida entre `StremioLink` y `NuvioLink`.
- Se valida que el id de IMDb sea `tt` seguido de dígitos, como hoy, y que el de TMDB sea solo dígitos; con un id que no valida no hay enlace y se abre la app.
- `<queries>` del manifiesto cambia `org.xbmc.kodi` por `com.nuvio.tv` y `com.nuvio.app`, y conserva `com.stremio.one`. Los permisos no cambian.
- Cuando el destino no está instalado, el nombre que se muestra es "Nuvio" o "Stremio" en lugar del nombre del paquete, en el mensaje del trampolín y en "Abrir en".
- El propósito de la especificación `fuente-trakt` menciona Kodi en otro dispositivo como origen del visionado, lo que sigue siendo cierto: Kodi deja de ser destino, no fuente.
- Fase 1: `targetOrDefault` devuelve `NUVIO` solo para `null`, `""` y `org.xbmc.kodi`, y deja pasar cualquier otro paquete. Las entradas de Movistar Plus llevan `S.target=com.movistarplus.androidtv` y `TrampolineActivity` pasa ese valor por `targetOrDefault`, así que convertir en Nuvio todo paquete que no esté en `TARGETS` las abriría en Nuvio. Deben abrirse siempre en la app de Movistar Plus (elegido por el usuario). `opensOfficialMovistarApp` lo comprueba.
- Fase 1: `SourcesServiceTest.targetChoiceIsKeptPerSource` guarda Stremio como elección de Trakt en lugar de Nuvio. Al ser Nuvio el destino por defecto, guardarlo no distinguiría la elección guardada del valor por defecto de la otra fuente, y el test dejaría de comprobar lo que comprueba.
- Fase 1: el trampolín abre el enlace de Nuvio con `FLAG_ACTIVITY_CLEAR_TASK` (`Trampoline.opensLinkInFreshTask`). En la TCL C725, con Nuvio ya abierto en segundo plano, `FLAG_ACTIVITY_NEW_TASK` solo traía su tarea al frente sin entregar el enlace nuevo, y la película abría la ficha de la serie anterior. Stremio y Movistar Plus no cambian.
- Fase 1: en la prueba en la TV, la ficha de Nuvio no marcaba el episodio por el que se iba según Trakt (ofrecía "Reproducir T1 E1" en series con Trakt en S7·E3 o S4·E1, y "Reproducir" sin reanudar en la película), así que la suposición de que "su ficha ya marca el episodio" no se cumple. El README dice que en Nuvio se elige el episodio en la ficha. Abrir el episodio exacto sigue fuera del alcance.
- Fuera del alcance: Kodi como destino, abrir el episodio exacto o reanudar la reproducción en Nuvio, la app móvil de Nuvio (NuvioMobile), las entradas de Movistar Plus y cambios en el launcher.

## Fases

### Fase 1: Las entradas de Trakt se abren en Nuvio o en Stremio

Tras actualizar el add-on y sincronizar, OK sobre una entrada de Trakt abre Nuvio en la ficha de la serie o la película. "Abrir en" alterna entre Nuvio y Stremio, y con Stremio la entrada abre el episodio como hasta ahora. Quien tenía Kodi pasa a Nuvio sin hacer nada.

#### Contratos

```java
// Dominio
final class StremioLink {
    static String episode(String showImdbId, int season, int episode);
    static String movie(String imdbId);
}

final class NuvioLink {
    static String series(String imdbId, String tmdbId);
    static String movie(String imdbId, String tmdbId);
}

final class OpenLinks {
    static OpenTarget episode(String targetPackage, String imdbId, String tmdbId, int season, int episode);
    static OpenTarget movie(String targetPackage, String imdbId, String tmdbId);
}

final class Trampoline {
    static final String NUVIO = "com.nuvio.tv";
    static final String NUVIO_PLAY = "com.nuvio.app";
    static final String STREMIO = "com.stremio.one";
    static final List<String> TARGETS = List.of(NUVIO, STREMIO);

    static String targetOrDefault(String target);
    static String installedEdition(String target, Predicate<String> installed);
    static String nextTarget(String current, Predicate<String> installed);
    static boolean opensLinkInFreshTask(String target);
    static String fallbackLabel(String target);
    static Action choose(boolean linkResolves, boolean appLaunchable);
}
```

```xml
<!-- Manifiesto -->
<queries>
    <package android:name="com.nuvio.tv" />
    <package android:name="com.nuvio.app" />
    <package android:name="com.stremio.one" />
    <package android:name="com.movistarplus.androidtv" />
</queries>
```

#### Tests

- `addons/seguir-viendo/app/src/test/java/io/github/eltorres/seguirviendo/NuvioLinkTest`
  - buildsImdbDetailLinks (Contenido abrible, Película abrible): `nuvio://series/tt1475582` y `nuvio://movie/tt0111161`
  - fallsBackToTmdb (Sin identificador de IMDb): `nuvio://tmdb/series/1399` y `nuvio://tmdb/movie/438631`
  - noLinkWithoutValidIds (Sin identificadores): sin ids, o con `tt0111161/../x` o `1399x`, devuelve `null`
- `addons/seguir-viendo/app/src/test/java/io/github/eltorres/seguirviendo/StremioLinkTest`
  - buildsEpisodeDeepLink (Episodio en Stremio, Stremio sin identificador de IMDb): se conserva
  - linksOnlyForStremio: se elimina, lo sustituye `OpenLinksTest`
- `addons/seguir-viendo/app/src/test/java/io/github/eltorres/seguirviendo/OpenLinksTest`
  - nuvioOpensTheDetailPage (Contenido abrible, Sin identificador de IMDb): con destino Nuvio el `OpenTarget` lleva el enlace de `NuvioLink`
  - stremioOpensTheEpisode (Episodio en Stremio): con destino Stremio lleva el enlace de `StremioLink` al episodio
  - stremioIgnoresTmdb (Stremio sin identificador de IMDb): con destino Stremio, solo id de TMDB y sin IMDb, no lleva enlace
- `addons/seguir-viendo/app/src/test/java/io/github/eltorres/seguirviendo/TrampolineTest`
  - opensNuvioByDefault (Destino por defecto): `null` y `""` dan `com.nuvio.tv`
  - keepsStremioChoice (Stremio elegido antes): `com.stremio.one` da `com.stremio.one`
  - treatsKodiAsDefault (Kodi elegido antes): `org.xbmc.kodi` da `com.nuvio.tv`
  - usesInstalledNuvioEdition (Edición de Nuvio instalada): con solo `com.nuvio.app` instalada da `com.nuvio.app`; con las dos, `com.nuvio.tv`; Stremio no cambia
  - cyclesThroughInstalledTargets (Cambiar de destino): Nuvio pasa a Stremio y Stremio a Nuvio, también con solo la edición de Google Play instalada
  - reportsMissingTargetApp (App de destino no instalada): se conserva, y `fallbackLabel` da "Nuvio" y "Stremio"
  - deepLinkWinsWhenItResolves: se conserva
  - nuvioOpensEachLinkInAFreshTask (Película abrible, con Nuvio ya abierto): las dos ediciones de Nuvio abren el enlace en una tarea nueva; Stremio y Movistar Plus no
  - opensOfficialMovistarApp: se conserva, y `targetOrDefault` deja `com.movistarplus.androidtv` sin cambios
- `addons/seguir-viendo/app/src/test/java/io/github/eltorres/seguirviendo/TraktPlaybackParserTest`
  - pausedEpisodeBecomesContinueItem (Contenido abrible): con destino Nuvio el enlace es `nuvio://series/tt14452776`
  - pausedEpisodeOpensInStremio (Episodio en Stremio): con destino Stremio el enlace sigue siendo `stremio:///detail/series/tt14452776/tt14452776:2:6`
  - movieWithoutRuntimeKeepsItsProgress (Película abrible): con destino Nuvio el enlace es el `nuvio://movie/` del id de IMDb del fixture
- `addons/seguir-viendo/app/src/test/java/io/github/eltorres/seguirviendo/TraktProgressParserTest`
  - el caso de siguiente episodio: con destino Nuvio el enlace es `nuvio://series/tt11280740`
- `addons/seguir-viendo/app/src/test/java/io/github/eltorres/seguirviendo/SourcesServiceTest`
  - el caso que cambia el destino de una fuente usa `Trampoline.STREMIO` en lugar de `Trampoline.KODI`, y la otra fuente da `Trampoline.NUVIO`, sin cambiar lo que comprueba
- Prueba en la TV (sin capa de pruebas de interfaz): Contenido abrible, Película abrible, Episodio en Stremio y Cambiar de destino, con NuvioTV y Stremio instalados

- [x] Crear `NuvioLink` a partir de `StremioLink` (misma validación `isImdb`, más una de dígitos para TMDB) y `NuvioLinkTest` a partir de `StremioLinkTest`. Quitar `StremioLink.target` y `linksOnlyForStremio`.
- [x] Crear `OpenLinks`, que elige `NuvioLink` o `StremioLink` según el destino guardado (`NUVIO` o `STREMIO`), no según la edición instalada, y devuelve el `OpenTarget` sin enlace para cualquier otro paquete. Crear `OpenLinksTest`.
- [x] En `TraktPlayback.item` y `TraktProgress.next`, usar `OpenLinks.episode` y `OpenLinks.movie` con los ids que ya leen para los pósters (`TraktJson.id(show, "tmdb")`, `TraktJson.id(movie, "tmdb")`, `WatchedShow.tmdbId`). Actualizar los enlaces esperados en `TraktPlaybackParserTest` y `TraktProgressParserTest` para el destino Nuvio y añadir `pausedEpisodeOpensInStremio`.
- [x] En `Trampoline`, quitar `KODI`, añadir `NUVIO` y `NUVIO_PLAY`, poner `TARGETS = List.of(NUVIO, STREMIO)`, hacer que `targetOrDefault` devuelva `NUVIO` para `null`, `""` y `org.xbmc.kodi`, y cualquier otro paquete sin cambios, añadir `installedEdition` y `fallbackLabel`, y que `nextTarget` cuente Nuvio como instalado si lo está cualquiera de sus ediciones. Actualizar `TrampolineTest` con los casos de arriba y `SourcesServiceTest`.
- [x] En `TrampolineActivity.onCreate`, resolver el paquete con `Trampoline.installedEdition` antes de construir `linkIntent` y `appIntent`, y usar `Trampoline.fallbackLabel` en `label`. En `MainActivity.label`, usar también `Trampoline.fallbackLabel` cuando el paquete no está instalado. Cambiar `<queries>` en `AndroidManifest.xml`.
- [x] Actualizar la documentación: `addons/seguir-viendo/README.md` (Nuvio y Stremio en la introducción, "Opens the app, not itself", "Straight to the episode", que en Nuvio abre la ficha de la serie o la película, "Open in" sin Kodi, "Tested on") y la fila de Seguir viendo en `addons/README.md`.
- [x] Probar en la TCL C725 con NuvioTV y Stremio instalados y conectados a la misma cuenta de Trakt: compilar con `./gradlew assembleRelease` en `addons/seguir-viendo`, instalar sobre la versión actual con `tools/b64push.py` y `pm install -r` (`addons/seguir-viendo/README.md`, "Build and install"), sincronizar y abrir desde el launcher un episodio a medias, un siguiente episodio y una película en Nuvio; cambiar "Abrir en" a Stremio, sincronizar y abrir el mismo episodio. Comprobar que "Abrir en" alterna entre Nuvio y Stremio. Capturas con `tools/tv.py --screenshot shots/nuvio-1.png`.
- [x] Verifica los cambios en cuanto a comprobación de tipos, linting y pruebas utilizando el comando de verificación del proyecto. Busca el comando en el archivo AGENTS.md o en la configuración del proyecto. Corrige cualquier problema que aparezca.

Archivos no previstos fase 1: ninguno.

## Siguiente paso

La Fase 1, la única del cambio, está implementada y probada en la TV. Revisa el cambio y, en una sesión nueva, ejecuta `/openspec-archive-change abrir-seguir-viendo-en-nuvio` para archivarlo y sincronizar sus especificaciones.
