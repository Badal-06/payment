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



# Dashboard

if menu=="Dashboard":

    st.title("💳 Payment Dashboard")


    status = check_status()

    if isinstance(status,dict) and "message" in status:
        st.success(status["message"])
    else:
        st.error(status)


    col1,col2,col3 = st.columns(3)


    with col1:

        st.metric(
            "Service",
            "Running"
        )


    with col2:

        cards=get_cards()

        if isinstance(cards,list):

            st.metric(
                "Total Cards",
                len(cards)
            )


    with col3:

        st.metric(
            "Platform",
            "Docker"
        )



# Add Card

elif menu=="Add Card":

    st.title("➕ Add Card")


    card={}

    card["cardNumber"]=st.text_input("Card Number")

    card["cardHolder"]=st.text_input("Card Holder")

    card["cvv"]=st.text_input("CVV")

    card["cardType"]=st.selectbox(
        "Card Type",
        ["Visa","MasterCard","RuPay"]
    )

    card["expiryDate"]=st.text_input(
        "Expiry Date"
    )

    card["balance"]=st.number_input(
        "Initial Balance",
        min_value=0
    )


    if st.button("Add Card"):

        result=add_card(card)

        st.json(result)



# View Cards

elif menu=="View Cards":

    st.title("💳 All Cards")


    cards = get_cards()


    if isinstance(cards,list):


        if len(cards)==0:

            st.info("No cards available")


        else:


            # Show only required fields

            clean_cards=[]


            for card in cards:

                clean_cards.append({

                    "Card Number": card.get("cardNumber"),
                    "Holder": card.get("cardHolder"),
                    "Type": card.get("cardType"),
                    "Expiry": card.get("expiryDate"),
                    "Balance": card.get("balance"),
                    "Status": card.get("status")

                })


            df=pd.DataFrame(clean_cards)


            st.dataframe(
                df,
                use_container_width=True
            )


    else:

        st.error(cards)



# Payment

elif menu=="Make Payment":

    st.title("💰 Make Payment")


    payment={}


    payment["cardNumber"]=st.text_input(
        "Card Number"
    )

    payment["cardType"]=st.text_input(
        "Card Type"
    )

    payment["cvv"]=st.text_input(
        "CVV"
    )

    payment["amount"]=st.number_input(
        "Amount",
        min_value=1
    )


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

            if isinstance(result, dict) and result.get("error"):
                st.error(result.get("error"))
            else:
                st.error(result)

            if "transaction" in st.session_state:
                del st.session_state["transaction"]


    # OTP Verification

    if "transaction" in st.session_state:


        st.subheader("🔐 OTP Verification")


        transaction = st.session_state["transaction"]


        # Handle both possible backend fields

        transaction_id = (
            transaction.get("transactionId")
            or transaction.get("id")
        )


        if transaction_id is None:

            st.error(
                "Transaction ID not found in API response"
            )

        else:

            otp = st.text_input(
                "Enter OTP"
            )


            if st.button("Verify"):

                data = {
                    "transactionId": transaction_id,
                    "otp": otp
                }

                response = verify_payment(data)

                if isinstance(response, dict) and "error" not in response:
                    st.success("OTP Verified Successfully")
                    st.json(response)

                    # Clear old transaction
                    del st.session_state["transaction"]
                else:
                    st.error(response)


# History

elif menu=="Transaction History":

    st.title("📜 History")


    card=st.text_input(
        "Card Number"
    )


    if st.button("Search"):

        st.json(
            transaction_history(card)
        )



# Delete

elif menu=="Delete Card":

    st.title("🗑 Delete Card")


    card=st.text_input(
        "Card Number"
    )


    if st.button("Delete"):

        st.json(
            delete_card(card)
        )



# Topup

elif menu=="Top Up Card":

    st.title("💰 Top Up")


    data={}

    data["cardNumber"]=st.text_input(
        "Card Number"
    )

    data["amount"]=st.number_input(
        "Amount"
    )

    data["updatedBy"]=st.text_input(
        "Updated By"
    )


    if st.button("Topup"):

        st.json(
            topup_card(data)
        )



# Refund

elif menu=="Refund":

    st.title("Refund")

    tid=st.text_input(
        "Transaction ID"
    )


    if st.button("Refund"):

        st.json(
            refund(tid)
        )



# Fraud

elif menu=="Fraud Check":

    st.title("Security Check")

    tid=st.text_input(
        "Transaction ID"
    )


    if st.button("Check"):

        st.json(
            fraud_check(tid)
        )