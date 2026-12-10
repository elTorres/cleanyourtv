package io.github.eltorres.seguirviendo;

final class NuvioLink {
    private NuvioLink() {
    }

    static String series(String imdbId, String tmdbId) {
        return link("series", imdbId, tmdbId);
    }

    static String movie(String imdbId, String tmdbId) {
        return link("movie", imdbId, tmdbId);
    }

    private static String link(String type, String imdbId, String tmdbId) {
        if (isImdb(imdbId)) return "nuvio://" + type + "/" + imdbId;
        if (isTmdb(tmdbId)) return "nuvio://tmdb/" + type + "/" + tmdbId;
        return null;
    }

    private static boolean isImdb(String id) {
        return id != null && id.matches("tt\\d+");
    }

    private static boolean isTmdb(String id) {
        return id != null && id.matches("\\d+");
    }
}
