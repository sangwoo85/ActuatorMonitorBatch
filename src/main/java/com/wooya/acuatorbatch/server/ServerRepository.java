package com.wooya.acuatorbatch.server;

import java.util.List;

/**
 * DB에서 배치 수집 대상 서버 목록을 읽는 저장소 계약이다.
 */
public interface ServerRepository {

    /**
     * 현재 수집해야 할 서버 목록을 조회한다.
     */
    List<ServerInfo> findAllTargets();
}
