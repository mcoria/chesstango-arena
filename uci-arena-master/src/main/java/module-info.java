module net.chesstango.arena.master {
    exports net.chesstango.arena.master;
    exports net.chesstango.arena.master.common;

    requires net.chesstango.board;
    requires net.chesstango.engine;
    requires net.chesstango.evaluation;
    requires net.chesstango.gardel;
    requires net.chesstango.piazzolla;
    requires net.chesstango.search;
    requires net.chesstango.uci.engine;
    requires net.chesstango.uci.gui;
    requires net.chesstango.arena.core;
    requires net.chesstango.arena.worker;
    requires net.chesstango.arena.ipc;
    requires net.chesstango.goyeneche;

    requires org.slf4j;
    requires org.apache.commons.pool2;
    requires org.apache.commons.cli;

    requires static lombok;
    requires com.rabbitmq.client;
    requires net.chesstango.arena.reports;
}