package com.fooddelivery.repository;
import com.fooddelivery.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface DeliveryPersonRepository extends JpaRepository<DeliveryPerson, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select d from DeliveryPerson d where d.id = :id")
    Optional<DeliveryPerson> lockById(Long id);
}
