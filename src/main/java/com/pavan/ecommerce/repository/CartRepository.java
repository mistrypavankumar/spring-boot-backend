package com.pavan.ecommerce.repository;

import com.pavan.ecommerce.model.Cart;
import com.pavan.ecommerce.model.Product;
import com.pavan.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Cart findByUserAndProduct(User user, Product product);

    List<Cart> findByUserId(String userId);

    void deleteByUserAndProduct(User user, Product product);

    List<Cart> findByUser(User user);

    void deleteByUser(User user);
}
