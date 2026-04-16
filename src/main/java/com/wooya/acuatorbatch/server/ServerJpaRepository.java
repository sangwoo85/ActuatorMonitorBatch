package com.wooya.acuatorbatch.server;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServerJpaRepository extends JpaRepository<ServerEntity, String> {
}
