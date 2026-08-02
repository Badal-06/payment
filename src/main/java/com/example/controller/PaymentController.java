package com.example.controller;

import java.util.List;

import com.example.request.CardResponse;
import java.util.stream.Collectors;

import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.model.CreditCard;
import com.example.model.RecurringPayment;
import com.example.model.Transaction;
import com.example.request.OtpVerificationRequest;
import com.example.request.PaymentRequest;
import com.example.request.TopUpRequest;
import com.example.service.PaymentService;
import com.example.service.RecurringService;
import com.example.service.TransactionNotFoundException;

import org.slf4j.Logger;

/**
 * Controller for handling payment-related operations.
 */
@RestController
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService; // Service to handle payment logic
    private final RecurringService recurringService; // Service to handle recurring logic

    public PaymentController(PaymentService paymentService, RecurringService recurringService) {
        this.paymentService = paymentService;
        this.recurringService = recurringService;
    }

    /**
     * Health check endpoint to verify if the payment service is running.
     * 
     * @return A message indicating the service status.
     */
    @GetMapping("/status")
    public String status() {
        return "Payment Service is up and running!";
    }

    /**
     * Endpoint to add a new credit card.
     * 
     * @param creditCard The credit card details to be added.
     * @return ResponseEntity containing the created CreditCard and HTTP status.
     */
    @PostMapping("/addcard")
    public ResponseEntity<CreditCard> addCreditCard(@RequestBody CreditCard creditCard) {
        CreditCard card = paymentService.addCreditCard(creditCard); // Add credit card using the service
        return new ResponseEntity<>(card, HttpStatus.CREATED); // Return the created card with 201 status
    }

    /**
     * Endpoint to initiate a payment transaction.
     * 
     * @param request The payment request containing card details and amount.
     * @return ResponseEntity containing the initiated Transaction.
     */

    @PostMapping("/initiate")
    public ResponseEntity<Transaction> initiatePayment(@RequestBody PaymentRequest request) {
        Transaction transaction = paymentService.initiatePayment(request.getCardNumber(), request.getCardType(),
                request.getCvv(),
                request.getAmount()); // Initiate payment using the service
        return ResponseEntity.ok(transaction); // Return the transaction details with 200 status
    }

    /**
     * Endpoint to verify an OTP for a payment transaction.
     * 
     * @param request The request containing transaction ID and OTP.
     * @return ResponseEntity containing the verified Transaction.
     */

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequest request) {
        try {
            Transaction transaction = paymentService.verifyOtp(request.getTransactionId(), request.getOtp());
            return ResponseEntity.ok(transaction);
        } catch (IllegalArgumentException ex) {
            logger.warn("OTP verification failed: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error during OTP verification", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error during OTP verification");
        }
    }

    /**
     * Endpoint to process a refund for a payment transaction.
     * 
     * @param transactionId The ID of the transaction to be refunded.
     * @return ResponseEntity containing the refunded Transaction.
     */

    /**
     * Endpoint to update a credit card's information.
     * 
     * @param creditCard The updated credit card details.
     * @return ResponseEntity containing the updated CreditCard.
     */

    @PutMapping("/updatecard")
    public ResponseEntity<CreditCard> updateCreditCard(@RequestBody CreditCard creditCard) {
        CreditCard updatedCard = paymentService.updateCreditCard(creditCard); // Update credit card details using the
                                                                              // service
        return ResponseEntity.ok(updatedCard); // Return the updated card with 200 status
    }

    /**
     * Endpoint to delete a saved credit card.
     * 
     * @param cardNumber The credit card number to delete.
     * @return ResponseEntity with status of deletion.
     */
    @DeleteMapping("/deletecard/{cardNumber}")
    public ResponseEntity<?> deleteCreditCard(@PathVariable String cardNumber) {
        try {
            paymentService.deleteCreditCard(cardNumber); // Delete the credit card using the service
            return ResponseEntity.noContent().build(); // Return 204 status with no content
        } catch (IllegalArgumentException ex) {
            logger.warn("Credit card deletion failed: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error deleting credit card", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    /**
     * Delete all credit card records matching the given card number (bulk delete).
     * Useful when duplicate card entries exist.
     */
    @DeleteMapping("/deletecards/{cardNumber}")
    public ResponseEntity<?> deleteAllCreditCards(@PathVariable String cardNumber) {
        try {
            paymentService.deleteAllCreditCardsByNumber(cardNumber);
            return ResponseEntity.ok("Deleted all cards with number: " + cardNumber);
        } catch (Exception ex) {
            logger.error("Unexpected error deleting credit cards", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    /**
     * Endpoint to get all stored credit cards.
     * 
     * @return ResponseEntity containing the list of credit cards and HTTP status.
     */
    @GetMapping("/allcards")
    public ResponseEntity<List<CardResponse>> getAllCreditCards() {

        List<CardResponse> cards = paymentService.getAllCreditCards().stream()
                .map(card -> new CardResponse(
                        card.getCardNumber(),
                        card.getCardHolder(),
                        card.getCardType(),
                        card.getExpiryDate() != null ? card.getExpiryDate().toString() : null,
                        card.getBalance(),
                        card.getStatus()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(cards);
    }

    /**
     * Endpoint to process a refund for a payment transaction.
     * 
     * @param transactionId The ID of the transaction to be refunded.
     * @return ResponseEntity containing the refunded Transaction.
     */

    @PostMapping("/refund")
    public ResponseEntity<Transaction> refundPayment(@RequestBody String transactionId) {
        Transaction refundedTransaction = paymentService.refundPayment(transactionId); // Refund payment using the
        logger.info(" In refund section "); // service
        return ResponseEntity.ok(refundedTransaction); // Return the refunded transaction details with 200 status
    }

    /**
     * Endpoint to get the transaction history for a specific credit card.
     * 
     * @param cardNumber The card number to fetch transaction history for.
     * @return ResponseEntity containing the list of transactions.
     */
    @GetMapping("/history/{cardNumber}")
    public ResponseEntity<List<Transaction>> getTransactionHistory(@PathVariable String cardNumber) {
        List<Transaction> transactions = paymentService.getTransactionHistory(cardNumber); // Fetch transaction history
        return ResponseEntity.ok(transactions); // Return the transaction list with 200 status
    }

    /**
     * Endpoint to set up recurring payments for a credit card.
     * 
     * @param request The payment request with details about the recurrence.
     * @return ResponseEntity containing the recurring payment details.
     */

    @PostMapping("/recurring")
    public ResponseEntity<String> setupRecurringPayment(@RequestBody RecurringPayment request) {
        // Log the start of the recurring payment setup process
        logger.info("Setting up recurring payment for card: {} with amount: {}", request.getCardNumber(),
                request.getAmount());

        try {
            // Use the recurringService instance to set up the recurring payment
            String scheduleId = recurringService.setupRecurringPayment(request);

            // Log the successful setup
            logger.info("Recurring payment scheduled with ID: {}", scheduleId);

            // Return a response with the schedule ID and 200 OK status
            return ResponseEntity.ok("Recurring payment scheduled with ID: " + scheduleId);
        } catch (IllegalArgumentException ex) {
            // Log the error if any validation or processing issue occurs
            logger.error("Failed to set up recurring payment: {}", ex.getMessage());

            // Return a bad request response with the error message
            return ResponseEntity.badRequest().body("Failed to set up recurring payment: " + ex.getMessage());
        } catch (Exception ex) {
            // Log any other unexpected errors
            logger.error("Unexpected error occurred: {}", ex.getMessage());

            // Return a server error response
            return ResponseEntity.status(500).body("Internal server error occurred while setting up recurring payment");
        }

    }

    /**
     * Endpoint to check the status of a specific payment transaction.
     * 
     * @param transactionId The transaction ID to check.
     * @return ResponseEntity containing the transaction status.
     */
    @GetMapping("/status/{transactionId}")
    public ResponseEntity<String> getTransactionStatus(@PathVariable String transactionId) {
        try {
            String status = paymentService.getTransactionStatus(transactionId);
            return ResponseEntity.ok(status);
        } catch (TransactionNotFoundException e) {
            // Return 404 Not Found if the transaction is not found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            // Handle generic exceptions with a 500 Internal Server Error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while fetching transaction status.");
        }
    }

    /**
     * Endpoint to cancel a pending transaction.
     * 
     * @param transactionId The ID of the transaction to cancel.
     * @return ResponseEntity indicating success or failure of the cancellation.
     */
    @PostMapping("/cancel/{transactionId}")
    public ResponseEntity<String> cancelTransaction(@PathVariable String transactionId) {
        paymentService.cancelTransaction(transactionId); // Cancel the transaction
        return ResponseEntity.ok("Transaction canceled successfully");
    }

    /**
     * Endpoint to check for potential fraud in a transaction.
     * 
     * @param transactionId The transaction ID to check for fraud.
     * @return ResponseEntity indicating whether fraud is suspected.
     */
    @GetMapping("/fraud-check/{transactionId}")
    public ResponseEntity<Boolean> fraudCheck(@PathVariable String transactionId) {
        boolean isFraudulent = paymentService.checkForFraud(transactionId); // Check if the transaction is fraudulent
        return ResponseEntity.ok(isFraudulent); // Return fraud status with 200 status
    }

    @PutMapping("/topupcard")
    public ResponseEntity<CreditCard> topupCreditCard(@RequestBody TopUpRequest topUpRequest) throws Exception {
        // Call the service layer to top-up the card
        CreditCard updatedCard = paymentService.topupCreditCard(
                topUpRequest.getCardNumber(),
                topUpRequest.getAmount(),
                topUpRequest.getUpdatedBy());

        return ResponseEntity.ok(updatedCard); // Return the updated card with 200 status
    }

}
