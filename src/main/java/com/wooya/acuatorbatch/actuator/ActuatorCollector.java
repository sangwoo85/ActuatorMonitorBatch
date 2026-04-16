package com.wooya.acuatorbatch.actuator;

import com.wooya.acuatorbatch.common.TimeProvider;
import com.wooya.acuatorbatch.server.ServerInfo;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ActuatorCollector {

    private final ActuatorClient actuatorClient;
    private final TimeProvider timeProvider;

    public ActuatorCollector(ActuatorClient actuatorClient, TimeProvider timeProvider) {
        this.actuatorClient = actuatorClient;
        this.timeProvider = timeProvider;
    }

    public ActuatorResult collect(ServerInfo serverInfo) {
        List<ActuatorEndpointResult> endpointResults = actuatorClient.fetch(serverInfo);
        return new ActuatorResult(
                serverInfo,
                timeProvider.now(),
                resolveStatus(endpointResults),
                endpointResults
        );
    }

    private ActuatorStatus resolveStatus(List<ActuatorEndpointResult> endpointResults) {
        long successCount = endpointResults.stream()
                .filter(ActuatorEndpointResult::success)
                .count();

        if (endpointResults.isEmpty() || successCount == 0) {
            return ActuatorStatus.FAILURE;
        }

        if (successCount == endpointResults.size()) {
            return ActuatorStatus.SUCCESS;
        }

        return ActuatorStatus.PARTIAL_SUCCESS;
    }
}
