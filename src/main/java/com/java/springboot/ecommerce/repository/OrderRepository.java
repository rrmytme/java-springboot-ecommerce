package com.java.springboot.ecommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.java.springboot.ecommerce.entity.OrderEntity;
import com.java.springboot.ecommerce.entity.UserEntity;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long>, JpaSpecificationExecutor<OrderEntity> {
    List<OrderEntity> findByUser(UserEntity user);
    List<OrderEntity> findByUserOrderByCreatedAtDesc(UserEntity user);
    List<OrderEntity> findAllByOrderByCreatedAtDesc();
}
