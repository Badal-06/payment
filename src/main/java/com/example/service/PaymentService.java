package com.example.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.model.CreditCard;
import com.example.model.CreditCardType;
import com.example.model.OTPRequest;
import com.example.model.Transaction;
import com.example.repository.CreditCardRepository;
import com.example.repository.OTPRequestRepository;
import com.example.repository.TransactionRepository;

/**
 * Service class responsible for handling payment operations like adding credit
 * cards, initiating payments, and OTP verification.
 */
@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private OTPRequestRepository otpRequestRepository;

    @Autowired
    public PaymentService(TransactionRepository transactionRepository, CreditCardRepository creditCardRepository) {
        this.transactionRepository = transactionRepository;
        this.creditCardRepository = creditCardRepository;
    }

    /**
     * Adds a new credit card.
     * Prevents duplicate card numbers.
     */
    public CreditCard addCreditCard(CreditCard creditCard) {
        if (creditCardRepository.existsByCardNumber(creditCard.getCardNumber())) {
            throw new IllegalArgumentException(
                    "Card with number " + creditCard.getCardNumber() + " already exists.");
        }

        creditCard.setCreatedAt(LocalDateTime.now());
        creditCard.setUpdatedAt(LocalDateTime.now());

        return creditCardRepository.save(creditCard);
    }

    /**
     * Update the credit card details.
     */
    public CreditCard updateCreditCard(CreditCard creditCard) {
        CreditCard existingCard = creditCardRepository
                .findByCardNumber(creditCard.getCardNumber())
                .orElseThrow(() -> new IllegalArgumentException("Credit Card not found"));

        existingCard.setCardHolder(creditCard.getCardHolder());
        existingCard.setCardType(creditCard.getCardType());
        existingCard.setExpiryDate(creditCard.getExpiryDate());
        existingCard.setCvv(creditCard.getCvv());
        existingCard.setBalance(creditCard.getBalance());
        existingCard.setUpdatedAt(LocalDateTime.now());

        return creditCardRepository.save(existingCard);
    }

    /**
     * Deletes a credit card by its card number.
     */
    public void deleteCreditCard(String cardNumber) {
        CreditCard card = creditCardRepository
                .findByCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Credit Card not found"));

        creditCardRepository.delete(card);
    }

    /**
     * Deletes all credit card records that match the given card number.
     */
    public void deleteAllCreditCardsByNumber(String cardNumber) {
        creditCardRepository.deleteByCardNumber(cardNumber);
    }

    /**
     * Fetch all credit cards from the database.
     */
    public List<CreditCard> getAllCreditCards() {
        return creditCardRepository.findAll();
    }

    /**
     * Initiates a payment process.
     */
    public Transaction initiatePayment(String cardNumber, String cardType, String cvv, BigDecimal amount) {
        logger.info("Attempting payment for card {}", cardNumber);

        CreditCard creditCard = creditCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid card number"));

        if (!creditCard.getCvv().equals(cvv)) {
            throw new IllegalArgumentException("Invalid CVV");
        }

        if (creditCard.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        CreditCardType cardTypeEnum = CreditCardType.valueOf(cardType.toUpperCase());
        CreditCardType cardTypeFromCreditCard = CreditCardType.valueOf(creditCard.getCardType().toUpperCase());
        if (cardTypeEnum != cardTypeFromCreditCard) {
            throw new IllegalArgumentException("Card type mismatch");
        }

        Transaction transaction = new Transaction();
        transaction.setCreditCard(creditCard);
        transaction.setAmount(amount);
        transaction.setStatus("pending");
        transaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);

        String otp = generateOtp();
        OTPRequest otpRequest = new OTPRequest();
        otpRequest.setCreditCard(creditCard);
        otpRequest.setOtp(otp);
        otpRequest.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        otpRequestRepository.save(otpRequest);

        System.out.println("Generated OTP: " + otp);
        transaction.setOtp(otp);

        return transaction;
    }

    /**
     * Verifies the OTP for a given transaction.
     */
    public Transaction verifyOtp(String transactionId, String otp) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid transaction ID"));

        otpRequestRepository.findByOtpAndCreditCardIdAndExpiresAtAfter(
                otp,
                transaction.getCreditCard().getId(),
                LocalDateTime.now()
        ).orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));

        transaction.setStatus("approved");

        CreditCard creditCard = transaction.getCreditCard();
        creditCard.setBalance(creditCard.getBalance().subtract(transaction.getAmount()));

        transactionRepository.save(transaction);
        creditCardRepository.save(creditCard);

        return transaction;
    }

    /**
     * Helper method to generate a 6-digit OTP.
     */
    private String generateOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }

    /**
     * Refunds a payment for a given transaction.
     */
    public Transaction refundPayment(String transactionId) {
        logger.info("Attempting to refund transaction with ID: {}", transactionId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        BigDecimal refundAmount = transaction.getAmount();
        logger.info("Refund amount: {}", refundAmount);

        CreditCard creditCard = creditCardRepository.findByCardNumber(transaction.getCreditCard().getCardNumber())
                .orElseThrow(() -> new IllegalArgumentException("Credit card not found"));

        BigDecimal newBalance = creditCard.getBalance().add(refundAmount);
        creditCard.setBalance(newBalance);
        creditCardRepository.save(creditCard);

        transaction.setStatus("refunded");
        transactionRepository.save(transaction);

        logger.info("Refund successful. New balance: {}", newBalance);

        return transaction;
    }

    /**
     * Retrieves the transaction history for a given credit card number.
     */
    public List<Transaction> getTransactionHistory(String cardNumber) {
        logger.info("Fetching transactions for credit card number: {}", cardNumber);

        CreditCard creditCard = creditCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Credit card not found for card number: " + cardNumber));

        ObjectId creditCardId = new ObjectId(creditCard.getId());
        List<Transaction> transactions = transactionRepository.findByCreditCardRef(creditCardId);

        if (transactions.isEmpty()) {
            logger.warn("No transactions found for credit card number: {}", cardNumber);
        } else {
            logger.info("Found {} transactions for credit card number: {}", transactions.size(), cardNumber);
        }

        return transactions;
    }

    public String getTransactionStatus(String transactionId) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);

        if (transaction.isEmpty()) {
            throw new IllegalArgumentException("Transaction not found for ID: " + transactionId);
        }

        return transaction.get().getStatus();
    }

    public void cancelTransaction(String transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found with ID: " + transactionId));

        if ("COMPLETED".equals(transaction.getStatus())) {
            throw new UnsupportedOperationException("Cannot cancel a completed transaction.");
        } else if ("CANCELED".equals(transaction.getStatus())) {
            throw new UnsupportedOperationException("Transaction is already canceled.");
        }

        transaction.setStatus("CANCELED");
        transaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);

        logger.info("Transaction with ID {} has been canceled.", transactionId);
    }

    public boolean checkForFraud(String transactionId) {
        if (transactionId == null || transactionId.isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }

        return transactionId.toLowerCase().contains("fraud");
    }

    public CreditCard topupCreditCard(String cardNumber,
                                      BigDecimal amount,
                                      String updatedBy) throws Exception {
        CreditCard card = creditCardRepository
                .findByCardNumber(cardNumber)
                .orElseThrow(() -> new Exception("Card with number " + cardNumber + " not found."));

        card.topUp(amount);
        card.setUpdatedBy(updatedBy);
        card.setUpdatedAt(LocalDateTime.now());

        return creditCardRepository.save(card);
    }
}
