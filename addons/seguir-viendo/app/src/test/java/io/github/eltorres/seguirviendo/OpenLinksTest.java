package io.github.eltorres.seguirviendo;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class OpenLinksTest {

    @Test
    public void nuvioOpensTheDetailPage() {
        OpenTarget episode = OpenLinks.episode(Trampoline.NUVIO, "tt1475582", "1399", 1, 1);
        assertEquals(Trampoline.NUVIO, episode.targetPackage());
        assertEquals("nuvio://series/tt1475582", episode.deepLink());
        assertEquals("nuvio://movie/tt0111161", OpenLinks.movie(Trampoline.NUVIO, "tt0111161", "278").deepLink());
        assertEquals("nuvio://tmdb/series/1399", OpenLinks.episode(Trampoline.NUVIO, null, "1399", 1, 1).deepLink());
    }

    @Test
    public void stremioOpensTheEpisode() {
        OpenTarget episode = OpenLinks.episode(Trampoline.STREMIO, "tt1475582", "1399", 1, 1);
        assertEquals(Trampoline.STREMIO, episode.targetPackage());
        assertEquals("stremio:///detail/series/tt1475582/tt1475582:1:1", episode.deepLink());
        assertEquals("stremio:///detail/movie/tt0111161",
                OpenLinks.movie(Trampoline.STREMIO, "tt0111161", "278").deepLink());
    }

    @Test
    public void stremioIgnoresTmdb() {
        assertNull(OpenLinks.episode(Trampoline.STREMIO, null, "1399", 1, 1).deepLink());
        assertNull(OpenLinks.movie(Trampoline.STREMIO, null, "438631").deepLink());
    }

    @Test
    public void otherPackagesGetNoLink() {
        OpenTarget target = OpenLinks.movie(Trampoline.NUVIO_PLAY, "tt0111161", "278");
        assertEquals(Trampoline.NUVIO_PLAY, target.targetPackage());
        assertNull(target.deepLink());
    }
}
