package com.wooya.acuatorbatch.server;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ServerReader {

    private final ServerRepository serverRepository;

    public ServerReader(ServerRepository serverRepository) {
        this.serverRepository = serverRepository;
    }

    public List<ServerInfo> readTargets() {
        return serverRepository.findAllTargets();
    }
}
