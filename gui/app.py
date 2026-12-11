import streamlit as st
import pandas as pd

from api import *


st.set_page_config(
    page_title="Payment Dashboard",
    page_icon="💳",
    layout="wide"
)

st.sidebar.title("💳 Payment System")

menu = st.sidebar.selectbox(
    "Navigation",
    [
        "Dashboard",
        "Add Card",
        "View Cards",
        "Make Payment",
        "Transaction History",
        "Delete Card",
        "Top Up Card",
        "Refund",
        "Fraud Check"
    ]
)

if menu == "Dashboard":
    st.title("💳 Payment Dashboard")
    with st.spinner("Connecting to backend..."):
        status = check_status()
        cards = get_cards()

    if isinstance(status, dict) and "message" in status:
        st.success(status["message"])
    else:
        st.error(status)

    col1, col2, col3 = st.columns(3)
    with col1:
        st.metric("Service", "Running")
    with col2:
        if isinstance(cards, list):
            st.metric("Total Cards", len(cards))
    with col3:
        st.metric("Platform", "Render + Streamlit")

elif menu == "Add Card":
    st.title("➕ Add Card")
    card = {
        "cardNumber": st.text_input("Card Number"),
        "cardHolder": st.text_input("Card Holder"),
        "cvv": st.text_input("CVV"),
        "cardType": st.selectbox("Card Type", ["Visa", "MasterCard", "RuPay"]),
        "expiryDate": st.text_input("Expiry Date"),
        "balance": st.number_input("Initial Balance", min_value=0)
    }
    if st.button("Add Card"):
        st.json(add_card(card))

elif menu == "View Cards":
    st.title("💳 All Cards")
    cards = get_cards()
    if isinstance(cards, list):
        if len(cards) == 0:
            st.info("No cards available")
        else:
            clean_cards = [
                {
                    "Card Number": c.get("cardNumber"),
                    "Holder": c.get("cardHolder"),
                    "Type": c.get("cardType"),
                    "Expiry": c.get("expiryDate"),
                    "Balance": c.get("balance"),
                    "Status": c.get("status")
                }
                for c in cards
            ]
            st.dataframe(pd.DataFrame(clean_cards), use_container_width=True)
    else:
        st.error(cards)

elif menu == "Make Payment":
    st.title("💰 Make Payment")
    payment = {
        "cardNumber": st.text_input("Card Number"),
        "cardType": st.text_input("Card Type"),
        "cvv": st.text_input("CVV"),
        "amount": st.number_input("Amount", min_value=1)
    }
    if st.button("Initiate Payment"):
        result = initiate_payment(payment)
        has_transaction_id = isinstance(result, dict) and (
            result.get("id") or result.get("transactionId")
        )
        if has_transaction_id and "error" not in result:
            st.session_state["transaction"] = result
            st.success("Payment initiated successfully")
            st.json(result)
        else:
            st.error(result.get("error") if isinstance(result, dict) and result.get("error") else result)
            st.session_state.pop("transaction", None)

    if "transaction" in st.session_state:
        st.subheader("🔐 OTP Verification")
        transaction = st.session_state["transaction"]
        transaction_id = transaction.get("transactionId") or transaction.get("id")
        if transaction_id is None:
            st.error("Transaction ID not found in API response")
        else:
            otp = st.text_input("Enter OTP")
            if st.button("Verify"):
                response = verify_payment({"transactionId": transaction_id, "otp": otp})
                if isinstance(response, dict) and "error" not in response:
                    st.success("OTP Verified Successfully")
                    st.json(response)
                    del st.session_state["transaction"]
                else:
                    st.error(response)

elif menu == "Transaction History":
    st.title("📜 History")
    card = st.text_input("Card Number")
    if st.button("Search"):
        st.json(transaction_history(card))

elif menu == "Delete Card":
    st.title("🗑 Delete Card")
    card = st.text_input("Card Number")
    if st.button("Delete"):
        st.json(delete_card(card))

elif menu == "Top Up Card":
    st.title("💰 Top Up")
    data = {
        "cardNumber": st.text_input("Card Number"),
        "amount": st.number_input("Amount"),
        "updatedBy": st.text_input("Updated By")
    }
    if st.button("Topup"):
        st.json(topup_card(data))

elif menu == "Refund":
    st.title("Refund")
    tid = st.text_input("Transaction ID")
    if st.button("Refund"):
        st.json(refund(tid))

elif menu == "Fraud Check":
    st.title("Security Check")
    tid = st.text_input("Transaction ID")
    if st.button("Check"):
        st.json(fraud_check(tid))