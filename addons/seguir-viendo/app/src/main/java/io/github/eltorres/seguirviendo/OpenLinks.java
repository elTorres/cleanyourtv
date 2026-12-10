package io.github.eltorres.seguirviendo;

final class OpenLinks {
    private OpenLinks() {
    }

    static OpenTarget episode(String targetPackage, String imdbId, String tmdbId, int season, int episode) {
        if (Trampoline.NUVIO.equals(targetPackage)) {
            return new OpenTarget(targetPackage, NuvioLink.series(imdbId, tmdbId));
        }
        if (Trampoline.STREMIO.equals(targetPackage)) {
            return new OpenTarget(targetPackage, StremioLink.episode(imdbId, season, episode));
        }
        return new OpenTarget(targetPackage, null);
    }

    static OpenTarget movie(String targetPackage, String imdbId, String tmdbId) {
        if (Trampoline.NUVIO.equals(targetPackage)) {
            return new OpenTarget(targetPackage, NuvioLink.movie(imdbId, tmdbId));
        }
        if (Trampoline.STREMIO.equals(targetPackage)) {
            return new OpenTarget(targetPackage, StremioLink.movie(imdbId));
        }
        return new OpenTarget(targetPackage, null);
    }
}
