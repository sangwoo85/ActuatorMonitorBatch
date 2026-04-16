package com.wooya.acuatorbatch.redis;

import java.util.List;

/**
 * 수집된 서버 상태를 Redis에 저장하는 계약이다.
 */
public interface RedisStatusWriter {

    /**
     * 최신 서버 상태 스냅샷을 일괄 저장한다.
     */
    void writeAll(List<ServerStatusSnapshot> snapshots);
}
