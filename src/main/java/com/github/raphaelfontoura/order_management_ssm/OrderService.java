package com.github.raphaelfontoura.order_management_ssm;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
public class OrderService {
    
    private static final Log logger = LogFactory.getLog(OrderService.class);
    private StateMachine<OrderStates, OrderEvents> stateMachine;

    @Autowired
    private StateMachineFactory<OrderStates, OrderEvents> stateMachineFactory;

    public void newOrder() {
        initOrderSaga();
        validateOrder();
    }

    private void validateOrder() {
        logger.info("Validating order...");
        stateMachine.sendEvent(Mono.just(
            MessageBuilder.withPayload(OrderEvents.VALIDATE).build()
        )).subscribe(result -> logger.info(result.getResultType()));
        logger.info("Final state: " + stateMachine.getState().getId());
    }

    public void payOrder() {
        logger.info("Paying order...");
        stateMachine.sendEvent(Mono.just(
            MessageBuilder.withPayload(OrderEvents.PAY).build()
        )).subscribe(result -> logger.info(result.getResultType()));
        logger.info("Final state: " + stateMachine.getState().getId());
    }

    public void shipOrder() {
        logger.info("Shipping order...");
        stateMachine.sendEvent(Mono.just(
            MessageBuilder.withPayload(OrderEvents.SHIP).build()
        )).subscribe(result -> logger.info(result.getResultType()));
        logger.info("Final state: " + stateMachine.getState().getId());
    }

    public void completeOrder() {
        logger.info("Completing order...");
        stateMachine.sendEvent(Mono.just(
            MessageBuilder.withPayload(OrderEvents.COMPLETE).build()
        )).subscribe(result -> logger.info(result.getResultType()));
        logger.info("Final state: " + stateMachine.getState().getId());
        
        stopOrderSaga();
    }

    private void stopOrderSaga() {
        logger.info("Stopping saga...");
        stateMachine.stopReactively().subscribe();
    }

    private void initOrderSaga() {
        logger.info("Initializing order saga...");
        stateMachine = stateMachineFactory.getStateMachine();
        stateMachine.startReactively().subscribe();
        logger.info("Final state: " + stateMachine.getState().getId());
    }
}
