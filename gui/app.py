import os
import requests
import streamlit as st


def get_backend_url() -> str:
    try:
        if "BACKEND_URL" in st.secrets:
            return st.secrets["BACKEND_URL"].rstrip("/")
    except Exception:
        pass
    return os.getenv("BACKEND_URL", "http://localhost:8088").rstrip("/")


BASE_URL = get_backend_url()
TIMEOUT = 60


def _handle_response(resp):
    try:
        data = resp.json()
    except Exception:
        data = {"message": resp.text}
    if resp.status_code >= 400:
        return data if isinstance(data, dict) else {"error": str(data)}
    return data


def check_status():
    try:
        resp = requests.get(f"{BASE_URL}/api/payments/status", timeout=TIMEOUT)
        if resp.status_code == 404:
            # Fallback if /status is not mapped on backend
            resp = requests.get(f"{BASE_URL}/api/cards", timeout=TIMEOUT)
            if resp.status_code < 400:
                return {"message": "Payment Service is Running"}
        return _handle_response(resp)
    except Exception as e:
        return f"Backend connection error: {e}"


def get_cards():
    try:
        resp = requests.get(f"{BASE_URL}/api/cards", timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return f"Error fetching cards: {e}"


def add_card(card: dict):
    try:
        resp = requests.post(f"{BASE_URL}/api/cards", json=card, timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}


def initiate_payment(payment: dict):
    try:
        resp = requests.post(f"{BASE_URL}/api/payments/initiate", json=payment, timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}


def verify_payment(data: dict):
    try:
        resp = requests.post(f"{BASE_URL}/api/payments/verify-otp", json=data, timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}


def transaction_history(card_number: str):
    try:
        resp = requests.get(f"{BASE_URL}/api/transactions/{card_number}", timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}


def delete_card(card_number: str):
    try:
        resp = requests.delete(f"{BASE_URL}/api/cards/{card_number}", timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}


def topup_card(data: dict):
    try:
        resp = requests.post(f"{BASE_URL}/api/cards/topup", json=data, timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}


def refund(transaction_id: str):
    try:
        resp = requests.post(f"{BASE_URL}/api/payments/refund/{transaction_id}", timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}


def fraud_check(transaction_id: str):
    try:
        resp = requests.get(f"{BASE_URL}/api/payments/fraud-check/{transaction_id}", timeout=TIMEOUT)
        return _handle_response(resp)
    except Exception as e:
        return {"error": str(e)}