package com.example.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.model.CreditCard;

/**
 * CreditCardRepository provides CRUD operations and custom queries
 * for the CreditCard collection in MongoDB.
 */
public interface CreditCardRepository extends MongoRepository<CreditCard, String> {

    /**
     * Find credit card by card number.
     */
    Optional<CreditCard> findByCardNumber(String cardNumber);

    /**
     * Check if a card already exists.
     */
    boolean existsByCardNumber(String cardNumber);

    /**
     * Delete card by card number.
     */
    void deleteByCardNumber(String cardNumber);

}