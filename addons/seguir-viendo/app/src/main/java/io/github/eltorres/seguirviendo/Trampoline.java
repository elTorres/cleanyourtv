package io.github.eltorres.seguirviendo;

import java.util.List;
import java.util.function.Predicate;

final class Trampoline {
    static final String NUVIO = "com.nuvio.tv";
    static final String NUVIO_PLAY = "com.nuvio.app";
    static final String STREMIO = "com.stremio.one";
    static final List<String> TARGETS = List.of(NUVIO, STREMIO);
    private static final String RETIRED_KODI = "org.xbmc.kodi";

    enum Action { OPEN_LINK, OPEN_APP, MISSING }

    private Trampoline() {
    }

    static String targetOrDefault(String target) {
        boolean unset = target == null || target.isEmpty() || RETIRED_KODI.equals(target);
        return unset ? NUVIO : target;
    }

    static String installedEdition(String target, Predicate<String> installed) {
        if (NUVIO.equals(target) && !installed.test(NUVIO) && installed.test(NUVIO_PLAY)) return NUVIO_PLAY;
        return target;
    }

    static String nextTarget(String current, Predicate<String> installed) {
        int start = TARGETS.indexOf(current);
        for (int step = 1; step <= TARGETS.size(); step++) {
            String candidate = TARGETS.get(Math.floorMod(start + step, TARGETS.size()));
            if (installed.test(installedEdition(candidate, installed))) return candidate;
        }
        return targetOrDefault(current);
    }

    static boolean opensLinkInFreshTask(String target) {
        return NUVIO.equals(target) || NUVIO_PLAY.equals(target);
    }

    static String fallbackLabel(String target) {
        if (NUVIO.equals(target) || NUVIO_PLAY.equals(target)) return "Nuvio";
        if (STREMIO.equals(target)) return "Stremio";
        return target;
    }

    static Action choose(boolean linkResolves, boolean appLaunchable) {
        if (linkResolves) return Action.OPEN_LINK;
        return appLaunchable ? Action.OPEN_APP : Action.MISSING;
    }
}
