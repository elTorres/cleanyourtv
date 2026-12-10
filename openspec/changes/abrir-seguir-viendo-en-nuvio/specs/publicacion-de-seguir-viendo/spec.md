# Publicación de Seguir Viendo

## MODIFIED Requirements

### Requirement: Apertura a través del add-on

El sistema SHALL hacer que cada entrada abra el add-on, y que este abra el contenido en la app configurada para esa fuente, o esa app en su pantalla principal cuando no sepa abrir el contenido concreto.

#### Scenario: Contenido abrible

- Given una entrada de Trakt de una serie con identificador de IMDb y el destino en Nuvio, when la persona la abre desde el launcher, then Nuvio se abre en la ficha de esa serie

#### Scenario: Película abrible

- Given una entrada de Trakt de una película con identificador de IMDb y el destino en Nuvio, when la persona la abre desde el launcher, then Nuvio se abre en la ficha de esa película

#### Scenario: Sin identificador de IMDb

- Given una entrada de Trakt sin identificador de IMDb pero con identificador de TMDB y el destino en Nuvio, when la persona la abre desde el launcher, then Nuvio se abre en la ficha de ese contenido

#### Scenario: Sin identificadores

- Given una entrada de Trakt sin identificador de IMDb ni de TMDB y el destino en Nuvio, when la persona la abre desde el launcher, then Nuvio se abre en su pantalla principal

#### Scenario: Episodio en Stremio

- Given una entrada de Trakt de un episodio con identificador de IMDb y el destino en Stremio, when la persona la abre desde el launcher, then Stremio se abre en ese episodio

#### Scenario: Stremio sin identificador de IMDb

- Given una entrada de Trakt sin identificador de IMDb y el destino en Stremio, when la persona la abre desde el launcher, then Stremio se abre en su pantalla principal

#### Scenario: App de destino no instalada

- Given la app de destino de la fuente no está instalada, when la persona abre la entrada, then el add-on muestra un mensaje que lo indica y no se cierra sin más
