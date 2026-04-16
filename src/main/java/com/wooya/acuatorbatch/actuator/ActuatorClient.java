package com.wooya.acuatorbatch.actuator;

import com.wooya.acuatorbatch.server.ServerInfo;
import java.util.List;

/**
 * 단일 서버의 actuator endpoint를 호출하는 계약이다.
 */
public interface ActuatorClient {

    /**
     * 대상 서버에서 필요한 actuator endpoint를 조회한다.
     */
    List<ActuatorEndpointResult> fetch(ServerInfo serverInfo);
}
