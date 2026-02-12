package br.com.microservices.orchestrated.orchestratorservice.core.service;

import br.com.microservices.orchestrated.orchestratorservice.core.dto.Event;

import br.com.microservices.orchestrated.orchestratorservice.core.dto.History;
import br.com.microservices.orchestrated.orchestratorservice.core.enums.ETopics;
import br.com.microservices.orchestrated.orchestratorservice.core.producer.SagaOrchestratorProducer;
import br.com.microservices.orchestrated.orchestratorservice.core.saga.SagaExecutionController;
import br.com.microservices.orchestrated.orchestratorservice.core.utils.JsonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static br.com.microservices.orchestrated.orchestratorservice.core.enums.EEventSource.ORCHESTRATOR;
import static br.com.microservices.orchestrated.orchestratorservice.core.enums.ESagaStatus.FAIL;
import static br.com.microservices.orchestrated.orchestratorservice.core.enums.ESagaStatus.SUCCESS;
import static br.com.microservices.orchestrated.orchestratorservice.core.enums.ETopics.NOTIFY_ENDING;

@Service
@AllArgsConstructor
@Slf4j
public class OrchestratorService {

    private final SagaOrchestratorProducer producer;
    private final JsonUtil jsonUtil;
    private final SagaExecutionController sagaExecutionController;


    public void startSaga(Event event) {
        event.setStatus(SUCCESS);
        event.setSource(ORCHESTRATOR);
        var topic = getTopics(event);
        log.info("SAGA STARTED!");
        addHistory(event, "Saga started!");
        producer.sendEvent(jsonUtil.toJson(event), topic.getTopic());



    }

    public void finishSagaSuccess(Event event) {
        event.setStatus(SUCCESS);
        event.setSource(ORCHESTRATOR);
        log.info("SAGA FINISHED!");
        addHistory(event, "Saga finished!");
        notifyFinishedSaga(event);

    }


    public void continueSaga(Event event) {
        var topic = getTopics(event);
        log.info("SAGA CONTINUE FOR EVENT {} ", event.getId());
        producer.sendEvent(jsonUtil.toJson(event), topic.getTopic());
    }

    public void finishSagaFail(Event event) {
        event.setStatus(FAIL);
        event.setSource(ORCHESTRATOR);
        log.info("SAGA FINISHED WITH ERRORS!");
        addHistory(event, "Saga finished with errors!");
        notifyFinishedSaga(event);
    }

    private ETopics getTopics(Event event) {
        return sagaExecutionController.getNextTopic(event);
    }

    private void notifyFinishedSaga(Event event) {
        producer.sendEvent(jsonUtil.toJson(event), NOTIFY_ENDING.getTopic());
    }


    private void addHistory(Event event, String message) {
        var history = History
                .builder()
                .source(event.getSource())
                .status(event.getStatus())
                .message(message)
                .createdAt(LocalDateTime.now())
                .build();
        event.addToHistory(history);
    }
}
