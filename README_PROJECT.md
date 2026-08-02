# Payment Service — Project README

This README is a focused project overview with quick start steps and embedded GUI screenshots. The existing `README.md` remains unchanged.

## Overview
A simple payment microservice (Spring Boot + MongoDB) with a Streamlit GUI for managing cards, initiating payments with OTP verification, refunds, top-ups, and recurring payments.

## Screenshots

Payment Dashboard

![Payment Dashboard](src/PaymentDashboard.png)

Make Payment & OTP Verification

![Make Payment & OTP Verification](src/Makepayment&OTPverification.png)

View All Cards

![All Cards](src/AllCard.png)

Add Card

![Add Card](src/AddCard.png)

Transaction History

![History](src/History.png)

## Quick start (local)

Prerequisites:
- Java 17+, Maven
- Python 3.10+, Streamlit
- MongoDB (local or Docker)

Run backend (from repo root):

```powershell
mvn -f .\pom.xml spring-boot:run
```

Run GUI:

```powershell
cd gui
pip install -r requirements.txt
streamlit run app.py
```

Default API base URL: `http://localhost:8088/payment`. Override with `PAYMENT_API_URL` environment variable.

## Docker (optional)

Build & run backend image:

```powershell
docker build -t payment .
docker run -d --name pay123 -p 8088:8088 payment
```

Run GUI image (example):

```powershell
docker run -d --name payment-gui -p 8501:8501 -e PAYMENT_API_URL=http://host.docker.internal:8088/payment payment-gui
```

## Useful endpoints
- `GET /payment/status`
- `POST /payment/addcard`
- `GET /payment/allcards`
- `POST /payment/initiate`
- `POST /payment/verify`
- `DELETE /payment/deletecard/{cardNumber}`
- `DELETE /payment/deletecards/{cardNumber}` (bulk delete)

If you want this file moved, renamed, or a `gui/README.md` added instead, tell me which name you prefer and I'll create it.