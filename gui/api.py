import os
import requests

BASE_URL = os.getenv(
    "PAYMENT_API_URL",
    "http://localhost:8088/payment"
)

print("PAYMENT_API_URL:", os.getenv("PAYMENT_API_URL"))
print("BASE_URL:", BASE_URL)



def api_call(method, endpoint, data=None):

    try:

        url = f"{BASE_URL}{endpoint}"

        response = requests.request(
            method,
            url,
            json=data,
            timeout=10
        )


        if response.status_code in [200, 201, 204]:

            if response.text:

                try:
                    return response.json()

                except ValueError:
                    return {
                        "message": response.text
                    }

            return {
                "message": "Operation successful"
            }


        else:

            return {
                "error": response.text,
                "status": response.status_code
            }


    except Exception as e:

        return {
            "error": str(e)
        }



# Health

def check_status():

    return api_call(
        "GET",
        "/status"
    )



# Cards

def add_card(card):

    return api_call(
        "POST",
        "/addcard",
        card
    )


def get_cards():

    return api_call(
        "GET",
        "/allcards"
    )


def update_card(card):

    return api_call(
        "PUT",
        "/updatecard",
        card
    )


def delete_card(card_number):

    return api_call(
        "DELETE",
        f"/deletecard/{card_number}"
    )



# Payment

def initiate_payment(payment):

    return api_call(
        "POST",
        "/initiate",
        payment
    )


def verify_payment(data):

    return api_call(
        "POST",
        "/verify",
        data
    )



def transaction_history(card_number):

    return api_call(
        "GET",
        f"/history/{card_number}"
    )



def refund(transaction_id):

    return api_call(
        "POST",
        "/refund",
        transaction_id
    )



def transaction_status(transaction_id):

    return api_call(
        "GET",
        f"/status/{transaction_id}"
    )



def cancel_transaction(transaction_id):

    return api_call(
        "POST",
        f"/cancel/{transaction_id}"
    )



def fraud_check(transaction_id):

    return api_call(
        "GET",
        f"/fraud-check/{transaction_id}"
    )



def topup_card(data):

    return api_call(
        "PUT",
        "/topupcard",
        data
    )



def recurring_payment(data):

    return api_call(
        "POST",
        "/recurring",
        data
    )