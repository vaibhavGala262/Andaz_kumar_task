package com.yourname.viralityapi.repository;

import com.yourname.viralityapi.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BotRepository extends JpaRepository<Bot, UUID> {
}
