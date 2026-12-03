package com.cinematch.repository;

import com.cinematch.entity.InteractionAction;
import com.cinematch.entity.UserInteraction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface UserInteractionRepository extends JpaRepository<UserInteraction, Long> {

    Page<UserInteraction> findByUserIdAndActionOrderByCreatedAtDesc(
            UUID userId, InteractionAction action, Pageable pageable);

    Optional<UserInteraction> findByUserIdAndMovieIdAndAction(
            UUID userId, Long movieId, InteractionAction action);

    @Query("SELECT ui.movieId FROM UserInteraction ui WHERE ui.userId = :userId AND ui.action IN :actions")
    Set<Long> findMovieIdsByUserIdAndActionIn(
            @Param("userId") UUID userId,
            @Param("actions") List<InteractionAction> actions);

    List<UserInteraction> findByUserId(UUID userId);
}
