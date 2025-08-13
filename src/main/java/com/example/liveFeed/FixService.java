package com.example.liveFeed;

import org.springframework.stereotype.Service;
import quickfix.field.*;
import quickfix.fix42.ExecutionReport;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FixService {
    public String createFixExecutionReport(PriceUpdate priceUpdate) {
        String orderID = UUID.randomUUID().toString().substring(0, 8);
        String execID = UUID.randomUUID().toString().substring(0, 8);

        ExecutionReport executionReport = new ExecutionReport(
                new OrderID(orderID),
                new ExecID(execID),
                new ExecTransType(ExecTransType.NEW),
                new ExecType(ExecType.TRADE),
                new OrdStatus(OrdStatus.FILLED),
                new Symbol(priceUpdate.getSymbol()),
                new Side(Side.BUY),
                new LeavesQty(0),
                new CumQty(100),
                new AvgPx(0)
        );

        executionReport.set(new LastPx(priceUpdate.getPrice()));
        executionReport.set(new LastShares(100));
        executionReport.set(new TransactTime(LocalDateTime.now()));

        return executionReport.toString().replace('\u0001', '|');
    }
}