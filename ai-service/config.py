# ai-service/config.py
# Settings for the AI service. It only does detection: no database here
# (users, products and scan history live in the Spring Boot backend).
import os
from pathlib import Path

# Absolute folder of this file, so paths work no matter where you start python from
BASE_DIR = Path(__file__).resolve().parent


class Config:
    """Base configuration"""

    # Flask settings
    SECRET_KEY = os.getenv('SECRET_KEY', 'dev-secret-key-change-in-production')
    DEBUG = os.getenv('FLASK_DEBUG', 'True') == 'True'

    # YOLO model: MODEL_PATH from .env if given (relative paths are made absolute), else models/best.pt
    _model_path = os.getenv('MODEL_PATH')
    if _model_path and not Path(_model_path).is_absolute():
        MODEL_PATH = str(BASE_DIR / _model_path)
    elif _model_path:
        MODEL_PATH = _model_path
    else:
        MODEL_PATH = str(BASE_DIR / 'models' / 'best.pt')

    DETECTION_CONFIDENCE_THRESHOLD = float(os.getenv('CONFIDENCE_THRESHOLD', '0.1'))

    # CORS: normally only the backend calls this service (server to server, no CORS needed)
    CORS_ORIGINS = os.getenv('CORS_ORIGINS', 'http://localhost:5173').split(',')

    # Max request size (base64 images)
    MAX_CONTENT_LENGTH = 16 * 1024 * 1024  # 16MB


class DevelopmentConfig(Config):
    """Development configuration"""
    DEBUG = True


class ProductionConfig(Config):
    """Production configuration (used in Docker: FLASK_ENV=production)"""
    DEBUG = False


# Configuration dictionary
config = {
    'development': DevelopmentConfig,
    'production': ProductionConfig,
    'default': DevelopmentConfig
}
