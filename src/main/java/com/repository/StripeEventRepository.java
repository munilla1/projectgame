package com.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.model.StripeEventEntity;

public interface StripeEventRepository extends JpaRepository<StripeEventEntity, String> {
}