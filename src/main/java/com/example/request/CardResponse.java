package com.example.request;

import java.math.BigDecimal;

public class CardResponse {

    private String cardNumber;
    private String cardHolder;
    private String cardType;
    private String expiryDate;
    private BigDecimal balance;
    private String status;


    public CardResponse(
            String cardNumber,
            String cardHolder,
            String cardType,
            String expiryDate,
            BigDecimal balance,
            String status
    ){

        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
        this.cardType = cardType;
        this.expiryDate = expiryDate;
        this.balance = balance;
        this.status = status;
    }


    public String getCardNumber(){
        return cardNumber;
    }


    public String getCardHolder(){
        return cardHolder;
    }


    public String getCardType(){
        return cardType;
    }


    public String getExpiryDate(){
        return expiryDate;
    }


    public BigDecimal getBalance(){
        return balance;
    }


    public String getStatus(){
        return status;
    }

}