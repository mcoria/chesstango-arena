package net.chesstango.arena.core;


import net.chesstango.arena.core.reports.MatchesByClockReportTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * @author Mauricio Coria
 *
 */
@Suite
@SelectClasses({MatchTest.class, MatchesByClockReportTest.class})
public class UCIArenaTestSuite {
}
