package com.generalbytes.batm.server.extensions.extra.watchlists.ca;

import com.generalbytes.batm.server.extensions.watchlist.WatchListMatch;
import com.generalbytes.batm.server.extensions.watchlist.WatchListQuery;
import com.generalbytes.batm.server.extensions.watchlist.WatchListResult;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaWatchListTest {

    private static final String RESOURCE_PATH = "src/test/resources/";

    @TempDir
    Path tempDir;

    @Test
    void testCheckParsing_valid() {
        assertTrue(new CaWatchList().checkParsing(new File(RESOURCE_PATH, "ca-sanctions.xml")));
    }

    @ParameterizedTest
    @MethodSource("invalidSanctionFiles")
    void testCheckParsing_invalid(String content) throws IOException {
        Path file = Files.writeString(tempDir.resolve("ca-sanctions.xml.download"), content);

        assertFalse(new CaWatchList().checkParsing(file.toFile()));
    }

    private static Stream<Named<String>> invalidSanctionFiles() {
        return Stream.of(
            Named.of("notXml", "PK\u0003\u0004 xlsx content"),
            Named.of("noRecords", "<data-set></data-set>"),
            Named.of("oldElementNames", "<data-set><record><Country>Belarus</Country><Item>1</Item></record></data-set>"),
            Named.of("missingItem", "<data-set><record><Country-Pays>Belarus</Country-Pays></record></data-set>")
        );
    }

    @Test
    void testWatchlistPositive() {
        final CaWatchList caWatchList = new CaWatchList();

        caWatchList.init(RESOURCE_PATH);
        caWatchList.parseSanctionsList();

        String identityPublicId = null;
        final WatchListResult emptyResult = caWatchList.search(new WatchListQuery("Unknown", "NotProvided", identityPublicId));
        assertTrue(emptyResult.getMatches().isEmpty());

        final WatchListResult result = caWatchList.search(new WatchListQuery("Samuel Creighton", "Mumbengegwi", identityPublicId));
        assertEquals(WatchListResult.RESULT_TYPE_WATCHLIST_SEARCHED, result.getResultType());
        assertEquals(1, result.getMatches().size());

        final WatchListMatch match = result.getMatches().iterator().next();
        assertEquals(caWatchList.getName(), match.getWatchlistName());
        assertEquals(caWatchList.getId(), match.getWatchlistCode());
        assertEquals(100, match.getScore());
        assertEquals("Zimbabwe/26", match.getPartyId());
        assertTrue(match.getDetails().contains("Number: Zimbabwe/26"));
        assertTrue(match.getDetails().contains("partyIndex: Zimbabwe/26"));

        final WatchListResult scheduleNumberPartyIdResult = caWatchList.search(new WatchListQuery("Jumah", "Al-Ahmad", identityPublicId));
        final WatchListMatch scheduleNumberPartyIdMatch = scheduleNumberPartyIdResult.getMatches().iterator().next();
        assertEquals("Syria/2-60", scheduleNumberPartyIdMatch.getPartyId());
    }
}