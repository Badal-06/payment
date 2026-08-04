# Steps

1. Start Docker Desktop.
2. Change directory to the payment project.
   ```bash
   cd payment
   ```
3. Start services in detached mode.
   ```bash
   docker compose up -d
   ```
4. Start the payment GUI container.
   ```bash
   docker start payment-gui
   ```
5. Change directory to the `gui` folder.
   ```bash
   cd gui
   ```
6. Run the Streamlit app.
   ```bash
   streamlit run app.py
   ```
7. Open the app in your browser:
   - http://localhost:8501

## In Make Payment section

8. For OTP verification, view the OTP by following the container logs:
   ```bash
   docker logs -f pay123
   ```
