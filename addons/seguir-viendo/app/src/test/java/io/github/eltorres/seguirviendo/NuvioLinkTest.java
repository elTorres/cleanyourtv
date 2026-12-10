package io.github.eltorres.seguirviendo;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class NuvioLinkTest {

    @Test
    public void buildsImdbDetailLinks() {
        assertEquals("nuvio://series/tt1475582", NuvioLink.series("tt1475582", "1399"));
        assertEquals("nuvio://movie/tt0111161", NuvioLink.movie("tt0111161", "278"));
    }

    @Test
    public void fallsBackToTmdb() {
        assertEquals("nuvio://tmdb/series/1399", NuvioLink.series(null, "1399"));
        assertEquals("nuvio://tmdb/movie/438631", NuvioLink.movie("tt0111161/../x", "438631"));
    }

    @Test
    public void noLinkWithoutValidIds() {
        assertNull(NuvioLink.series(null, null));
        assertNull(NuvioLink.movie("tt0111161/../x", null));
        assertNull(NuvioLink.series(null, "1399x"));
    }
}
