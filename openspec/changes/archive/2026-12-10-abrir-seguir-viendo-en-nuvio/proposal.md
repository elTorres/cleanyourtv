# Abrir Seguir viendo en Nuvio

## Why

Las entradas de Trakt de "Seguir viendo" solo se abren en Stremio o en Kodi, y Nuvio, que también sincroniza con Trakt, no puede abrirlas: acepta el esquema `stremio://` solo para instalar add-ons. Se quiere usar Nuvio en la TV sin perder Stremio, y Kodi ya no se usa como destino.

## What Changes

- "Abrir en" alterna entre Nuvio y Stremio; Kodi deja de ser un destino.
- Nuvio es el destino por defecto: quien no tocó "Abrir en" o tenía Kodi pasa a Nuvio, y quien eligió Stremio sigue en Stremio.
- Con destino Nuvio, OK sobre una entrada abre la ficha de la serie o la película, por su id de IMDb o, sin él, por el de TMDB; sin ninguno abre Nuvio.
- Con destino Stremio, OK abre el episodio o la película como hasta ahora.
- Se abre la edición de Nuvio que esté instalada, la de GitHub o la de Google Play.
- Si el destino no está instalado, el aviso y "Abrir en" muestran "Nuvio" o "Stremio" en lugar del nombre del paquete.

## Capabilities

### New Capabilities

### Modified Capabilities

- `fuente-trakt`: la app de destino configurable pasa a ser Nuvio o Stremio, con Nuvio por defecto, y la elección de Kodi guardada pasa al destino por defecto.
- `publicacion-de-seguir-viendo`: la apertura a través del add-on abre la ficha en Nuvio o el episodio en Stremio según el destino.

## Impact

- Código del add-on `addons/seguir-viendo/`: `StremioLink`, `Trampoline`, `TrampolineActivity`, `MainActivity`, `TraktPlayback`, `TraktProgress`, y las clases nuevas `NuvioLink` y `OpenLinks`, con sus tests.
- `AndroidManifest.xml`: `<queries>` cambia `org.xbmc.kodi` por `com.nuvio.tv` y `com.nuvio.app`. Sin permisos nuevos.
- Depende de los enlaces públicos de NuvioTV (`nuvio://series/...`, `nuvio://movie/...`, `nuvio://tmdb/...`), que pueden cambiar en versiones futuras de esa app.
- Documentación: `addons/seguir-viendo/README.md` y la fila de Seguir viendo en `addons/README.md`.
- Sin cambios en el launcher ni en las entradas de Movistar Plus.
