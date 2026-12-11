import os
import requests
import streamlit as st

def get_backend_url() -> str:
    # 1. Check Streamlit Community Cloud Secrets
    try:
        if "BACKEND_URL" in st.secrets:
            return st.secrets["BACKEND_URL"].rstrip("/")
    except Exception:
        pass

    # 2. Check standard environment variables or fall back to local Spring Boot port
    return os.getenv("BACKEND_URL", "http://localhost:8088").rstrip("/")

BASE_URL = get_backend_url()