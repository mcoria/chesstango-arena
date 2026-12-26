package net.chesstango.uci.gui;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.goyeneche.requests.*;
import net.chesstango.goyeneche.responses.RspBestMove;
import net.chesstango.goyeneche.responses.UCIResponse;

/**
 * @author Mauricio Coria
 */
@Slf4j
class StateWaitRspBestMove implements StateWaitRsp {
    private final ControllerAbstract controllerAbstract;

    private volatile UCIResponse response;

    StateWaitRspBestMove(ControllerAbstract controllerAbstract) {
        this.controllerAbstract = controllerAbstract;
    }


    @Override
    public synchronized void do_bestMove(RspBestMove rspBestMove) {
        response = rspBestMove;
        notifyAll();
    }

    @Override
    public synchronized UCIResponse waitResponse(UCIRequest request) {
        try {
            boolean stopSent = false;
            while (response == null) {
                if (stopSent) {
                    wait(5000);
                    if (response == null) {
                        throw new NoResponseException(String.format("Engine %s has not provided any response after sending: %s",
                                controllerAbstract.getEngineName(),
                                request));
                    }
                } else {
                    long timeOut = calcTimeOut((ReqGo) request);
                    wait(timeOut);
                    if (response == null) {
                        controllerAbstract.sendRequestNoChangeState(UCIRequest.stop());
                    }
                    stopSent = true;
                }
            }
            return response;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    long calcTimeOut(ReqGo cmdGo) {
        return switch (cmdGo) {
            case ReqGoInfinite _ -> 1000 * 60 * 10;                         // 10 minutes
            case ReqGoTime reqGoTime -> reqGoTime.getTimeOut() + 1000;      // + 1 seg
            case ReqGoDepth _ -> 1000 * 60 * 2;                             // 2 minutes
            case ReqGoFast reqGoFast -> Math.max(reqGoFast.getWTime(), reqGoFast.getBTime()) + 5000;
            default -> 1000 * 60 * 2;                                       // 2 minutes
        };
    }
}
