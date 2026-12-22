module net.chesstango.arena.reports {
    exports net.chesstango.arena.reports;

    requires net.chesstango.reports;

    requires org.slf4j;

    requires static lombok;
    requires net.chesstango.arena.core;
    requires net.chesstango.gardel;
    requires net.chesstango.engine;
    requires net.chesstango.search;
}