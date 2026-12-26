package net.chesstango.arena.reports;

import net.chesstango.arena.core.MatchResult;
import net.chesstango.gardel.pgn.PGN;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class MatchesByWDLReportTest {

    @Test
    void testWithMatchResults_singlePGN() {
        MatchesByWDLReport report = new MatchesByWDLReport();

        report.withMatchResults(List.of(matchResult("Engine1", "Engine2", "1-0")));

        assertEquals(2, report.getReportRowModels().size());

        MatchesByWDLReport.ReportRowModel engine1Row = rowFor(report, "Engine1");
        assertEquals(1, engine1Row.getWonAsWhite());
        assertEquals(0, engine1Row.getWonAsBlack());
        assertEquals(0, engine1Row.getLostAsWhite());
        assertEquals(0, engine1Row.getLostAsBlack());
        assertEquals(0, engine1Row.getDrawsAsWhite());
        assertEquals(0, engine1Row.getDrawsAsBlack());
        assertEquals(1.0, engine1Row.getPuntosAsWhite());
        assertEquals(0.0, engine1Row.getPuntosAsBlack());
        assertEquals(1.0, engine1Row.getPuntosTotal());
        assertEquals(1, engine1Row.getPlayedGames());
        assertEquals(100.0, engine1Row.getWinPercentage());

        MatchesByWDLReport.ReportRowModel engine2Row = rowFor(report, "Engine2");
        assertEquals(0, engine2Row.getWonAsWhite());
        assertEquals(0, engine2Row.getWonAsBlack());
        assertEquals(0, engine2Row.getLostAsWhite());
        assertEquals(1, engine2Row.getLostAsBlack());
        assertEquals(0, engine2Row.getDrawsAsWhite());
        assertEquals(0, engine2Row.getDrawsAsBlack());
        assertEquals(0.0, engine2Row.getPuntosAsWhite());
        assertEquals(0.0, engine2Row.getPuntosAsBlack());
        assertEquals(0.0, engine2Row.getPuntosTotal());
        assertEquals(1, engine2Row.getPlayedGames());
        assertEquals(0.0, engine2Row.getWinPercentage());
    }

    @Test
    void testWithMatchResults_multiplePGNs() {
        MatchesByWDLReport report = new MatchesByWDLReport();

        List<MatchResult> matchResults = List.of(
                matchResult("Engine1", "Engine2", "1-0"),
                matchResult("Engine2", "Engine1", "1-0"),
                matchResult("Engine2", "Engine1", "0-1"),
                matchResult("Engine1", "Engine2", "0-1"),
                matchResult("Engine1", "Engine2", "1/2-1/2"),
                matchResult("Engine2", "Engine1", "1/2-1/2")
        );

        report.withMatchResults(matchResults);

        assertEquals(2, report.getReportRowModels().size());

        assertRow(rowFor(report, "Engine1"));
        assertRow(rowFor(report, "Engine2"));
    }

    private static void assertRow(MatchesByWDLReport.ReportRowModel row) {
        assertEquals(1, row.getWonAsWhite());
        assertEquals(1, row.getWonAsBlack());
        assertEquals(1, row.getLostAsWhite());
        assertEquals(1, row.getLostAsBlack());
        assertEquals(1, row.getDrawsAsWhite());
        assertEquals(1, row.getDrawsAsBlack());
        assertEquals(1.5, row.getPuntosAsWhite());
        assertEquals(1.5, row.getPuntosAsBlack());
        assertEquals(3.0, row.getPuntosTotal());
        assertEquals(6, row.getPlayedGames());
        assertEquals(50.0, row.getWinPercentage());
    }

    private static MatchesByWDLReport.ReportRowModel rowFor(MatchesByWDLReport report, String engineName) {
        return report.getReportRowModels().stream()
                .filter(row -> row.getEngineName().equals(engineName))
                .findFirst()
                .orElseThrow();
    }

    private static MatchResult matchResult(String white, String black, String result) {
        String pgnString = """
                [Event "Test"]
                [Site "?"]
                [Date "2024.01.01"]
                [Round "1"]
                [White "%s"]
                [Black "%s"]
                [Result "%s"]

                1. e4 e5 %s
                """.formatted(white, black, result, result);

        return new MatchResult(PGN.from(pgnString), null, null);
    }
}