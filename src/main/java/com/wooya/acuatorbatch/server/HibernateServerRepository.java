package com.wooya.acuatorbatch.server;

import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class HibernateServerRepository implements ServerRepository {

    private final ServerJpaRepository serverJpaRepository;

    public HibernateServerRepository(ServerJpaRepository serverJpaRepository) {
        this.serverJpaRepository = serverJpaRepository;
    }

    @Override
    public List<ServerInfo> findAllTargets() {
        return serverJpaRepository.findAll().stream()
                .map(entity -> new ServerInfo(
                        entity.getServerId(),
                        entity.getServerUrl(),
                        entity.getServerPort()
                ))
                .toList();
    }
}
