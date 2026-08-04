# Add Card Format

Use the following JSON format when adding card details:

```json
[
  {
    "cardNumber": "8888888888888881",
    "cardHolder": "Badal Panwar",
    "cardType": "Visa",
    "expiryDate": "2027-12-31",
    "balance": 10000
  }
]
```

Fields:
- `cardNumber`: Card number string
- `cardHolder`: Cardholder name
- `cardType`: Card type (for example, `Visa`)
- `expiryDate`: Expiration date in `YYYY-MM-DD` format
- `balance`: Numeric card balance
