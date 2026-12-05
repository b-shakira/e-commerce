package com.epam.ecommerce.repository;

import com.epam.ecommerce.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findByUser_UsernameOrderByIdDesc(String username);

    Optional<WishlistItem> findByUser_UsernameAndProduct_Id(String username, Long productId);

    boolean existsByUser_UsernameAndProduct_Id(String username, Long productId);
}
