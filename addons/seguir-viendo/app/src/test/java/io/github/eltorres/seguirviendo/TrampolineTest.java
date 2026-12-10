package io.github.eltorres.seguirviendo;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TrampolineTest {

    @Test
    public void opensNuvioByDefault() {
        assertEquals("com.nuvio.tv", Trampoline.targetOrDefault(null));
        assertEquals("com.nuvio.tv", Trampoline.targetOrDefault(""));
        assertEquals(Trampoline.Action.OPEN_APP, Trampoline.choose(false, true));
    }

    @Test
    public void keepsStremioChoice() {
        assertEquals("com.stremio.one", Trampoline.targetOrDefault("com.stremio.one"));
    }

    @Test
    public void treatsKodiAsDefault() {
        assertEquals("com.nuvio.tv", Trampoline.targetOrDefault("org.xbmc.kodi"));
    }

    @Test
    public void usesInstalledNuvioEdition() {
        assertEquals(Trampoline.NUVIO_PLAY,
                Trampoline.installedEdition(Trampoline.NUVIO, Trampoline.NUVIO_PLAY::equals));
        assertEquals(Trampoline.NUVIO, Trampoline.installedEdition(Trampoline.NUVIO, pkg -> true));
        assertEquals(Trampoline.STREMIO, Trampoline.installedEdition(Trampoline.STREMIO, pkg -> true));
        assertEquals(Trampoline.STREMIO, Trampoline.installedEdition(Trampoline.STREMIO, pkg -> false));
    }

    @Test
    public void nuvioOpensEachLinkInAFreshTask() {
        assertTrue(Trampoline.opensLinkInFreshTask(Trampoline.NUVIO));
        assertTrue(Trampoline.opensLinkInFreshTask(Trampoline.NUVIO_PLAY));
        assertFalse(Trampoline.opensLinkInFreshTask(Trampoline.STREMIO));
        assertFalse(Trampoline.opensLinkInFreshTask(MovistarViewings.APP));
    }

    @Test
    public void deepLinkWinsWhenItResolves() {
        assertEquals(Trampoline.Action.OPEN_LINK, Trampoline.choose(true, true));
    }

    @Test
    public void reportsMissingTargetApp() {
        assertEquals(Trampoline.Action.MISSING, Trampoline.choose(false, false));
        assertEquals("Nuvio", Trampoline.fallbackLabel(Trampoline.NUVIO));
        assertEquals("Nuvio", Trampoline.fallbackLabel(Trampoline.NUVIO_PLAY));
        assertEquals("Stremio", Trampoline.fallbackLabel(Trampoline.STREMIO));
    }

    @Test
    public void cyclesThroughInstalledTargets() {
        assertEquals(Trampoline.STREMIO, Trampoline.nextTarget(Trampoline.NUVIO, pkg -> true));
        assertEquals(Trampoline.NUVIO, Trampoline.nextTarget(Trampoline.STREMIO, pkg -> true));
        assertEquals(Trampoline.NUVIO,
                Trampoline.nextTarget(Trampoline.STREMIO, pkg -> !Trampoline.NUVIO.equals(pkg)));
        assertEquals(Trampoline.STREMIO,
                Trampoline.nextTarget(Trampoline.NUVIO, pkg -> !Trampoline.NUVIO.equals(pkg)));
        assertEquals(Trampoline.STREMIO, Trampoline.nextTarget(Trampoline.STREMIO, Trampoline.STREMIO::equals));
    }

    @Test
    public void opensOfficialMovistarApp() throws Exception {
        OpenTarget target = MovistarViewings.parse(Fixtures.read("movistar-viewings.json"), Fixtures.NOW).get(0).target();
        assertEquals(MovistarViewings.APP, target.targetPackage());
        assertEquals(MovistarViewings.APP, Trampoline.targetOrDefault(target.targetPackage()));
        String intent = WatchNextMapper.intentUri(target);
        assertEquals("intent:#Intent;component=io.github.eltorres.seguirviendo/.TrampolineActivity"
                + ";S.target=com.movistarplus.androidtv"
                + ";S.link=appmovistar%3A%2F%2Fmovistarplus.es%2Fficha%3Fid%3D9000102;end", intent);
        assertEquals(Trampoline.Action.OPEN_LINK, Trampoline.choose(true, true));
    }
}
