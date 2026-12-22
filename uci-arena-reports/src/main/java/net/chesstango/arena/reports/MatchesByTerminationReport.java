package net.chesstango.arena.reports;

import lombok.Getter;
import net.chesstango.arena.core.MatchResult;
import net.chesstango.gardel.pgn.PGN;
import net.chesstango.reports.Report;

import java.io.PrintStream;
import java.util.*;

/**
 * Este reporte resume el resultado de un conjunto de partidos
 *
 * @author Mauricio Coria
 */
public class MatchesByTerminationReport implements Report {

    private final List<ReportRowModel> reportRowModels = new ArrayList<>();

    private PrintStream out;

    private Comparator<? super ReportRowModel> theComparator = Comparator.comparing(row -> row.engineName);

    @Override
    public MatchesByTerminationReport printReport(PrintStream output) {
        out = output;
        print();
        return this;
    }

    /**
     * @param matchResults
     */
    public MatchesByTerminationReport withMatchResults(List<MatchResult> matchResults) {
        Set<String> engineNames = new HashSet<>();

        matchResults
                .stream()
                .map(MatchResult::pgn)
                .map(PGN::getWhite)
                .forEach(engineNames::add);

        matchResults
                .stream()
                .map(MatchResult::pgn)
                .map(PGN::getBlack)
                .forEach(engineNames::add);

        engineNames
                .stream()
                .map(engineName -> createRowModel(engineName, matchResults))
                .forEach(reportRowModels::add);

        return this;
    }

    public MatchesByTerminationReport sortBy(Comparator<ReportRowModel> comparator) {
        theComparator = comparator;
        return this;
    }


    private ReportRowModel createRowModel(String engineName, List<MatchResult> matchResult) {
        ReportRowModel row = new ReportRowModel();

        row.engineName = engineName;

        row.playedGames = matchResult
                .stream()
                .map(MatchResult::pgn)
                .filter(pgn -> Objects.equals(pgn.getWhite(), engineName) || Objects.equals(pgn.getBlack(), engineName))
                .count();

        row.normal = matchResult
                .stream()
                .map(MatchResult::pgn)
                .filter(pgn -> Objects.equals(pgn.getWhite(), engineName) || Objects.equals(pgn.getBlack(), engineName))
                .filter(pgn -> Objects.equals(PGN.Termination.NORMAL, pgn.getTermination()))
                .count();

        row.wonTimeOut = matchResult
                .stream()
                .map(MatchResult::pgn)
                .filter(pgn -> Objects.equals(pgn.getWhite(), engineName))
                .filter(pgn -> Objects.equals(PGN.Result.WHITE_WINS, pgn.getResult()))
                .filter(pgn -> Objects.equals(PGN.Termination.TIME_FORFEIT, pgn.getTermination()))
                .count();

        row.wonTimeOut += matchResult
                .stream()
                .map(MatchResult::pgn)
                .filter(pgn -> Objects.equals(pgn.getBlack(), engineName))
                .filter(pgn -> Objects.equals(PGN.Result.BLACK_WINS, pgn.getResult()))
                .filter(pgn -> Objects.equals(PGN.Termination.TIME_FORFEIT, pgn.getTermination()))
                .count();

        row.lostTimeOut = matchResult
                .stream()
                .map(MatchResult::pgn)
                .filter(pgn -> Objects.equals(pgn.getWhite(), engineName))
                .filter(pgn -> Objects.equals(PGN.Result.BLACK_WINS, pgn.getResult()))
                .filter(pgn -> Objects.equals(PGN.Termination.TIME_FORFEIT, pgn.getTermination()))
                .count();

        row.lostTimeOut += matchResult
                .stream()
                .map(MatchResult::pgn)
                .filter(pgn -> Objects.equals(pgn.getBlack(), engineName))
                .filter(pgn -> Objects.equals(PGN.Result.WHITE_WINS, pgn.getResult()))
                .filter(pgn -> Objects.equals(PGN.Termination.TIME_FORFEIT, pgn.getTermination()))
                .count();


        return row;
    }


    private void print() {
        out.print("\n Termination report \n");
        out.print(" __________________________________________________________________________________\n");
        out.print("|ENGINE NAME                        |   GAMES |  NORMAL |TIME OUT WON|TIME OUT LOST|\n");

        reportRowModels.stream()
                .sorted(theComparator)
                .forEach(row -> {
                    out.printf("|%34s |%8d |%8d |%11d |%12d |\n", row.engineName, row.playedGames, row.normal, row.wonTimeOut, row.lostTimeOut);
                });
        out.print(" ----------------------------------------------------------------------------------\n");
    }


    @Getter
    public static class ReportRowModel {
        String engineName;
        long normal;
        long wonTimeOut;
        long lostTimeOut;
        long playedGames;
    }

}

