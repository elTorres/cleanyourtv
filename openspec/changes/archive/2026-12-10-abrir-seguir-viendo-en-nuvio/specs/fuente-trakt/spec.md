# Fuente Trakt

## MODIFIED Requirements

### Requirement: App de destino configurable

El sistema SHALL abrir los elementos de Trakt en la app de destino elegida por la persona entre Stremio y Nuvio, Nuvio por defecto, y SHALL tratar como el destino por defecto la elección de Kodi que haya guardado una versión anterior del add-on.

#### Scenario: Destino por defecto

- Given la configuración por defecto, when la persona abre un elemento de Trakt, then se abre Nuvio

#### Scenario: Stremio elegido antes

- Given el add-on actualizado desde una versión en la que la persona eligió Stremio en "Abrir en", when abre un elemento de Trakt, then se abre Stremio y "Abrir en" muestra Stremio

#### Scenario: Kodi elegido antes

- Given el add-on actualizado desde una versión que tenía Kodi como destino, when la persona abre un elemento de Trakt, then se abre Nuvio y "Abrir en" muestra Nuvio

#### Scenario: Edición de Nuvio instalada

- Given solo está instalada la edición de Nuvio de la tienda de Google Play, when la persona abre un elemento de Trakt con destino Nuvio, then se abre esa edición

#### Scenario: Cambiar de destino

- Given Stremio y Nuvio instalados y el destino en Nuvio, when la persona elige "Abrir en", then el destino pasa a Stremio, y al elegirlo otra vez vuelve a Nuvio
