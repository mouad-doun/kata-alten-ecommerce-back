package fr.alten.producttrial.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.alten.producttrial.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}