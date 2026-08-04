from flask import Flask, request, jsonify
from flask_cors import CORS
from ultralytics import YOLO
from PIL import Image
import io
import base64
import os
from dotenv import load_dotenv
from config import config
from utils import get_category_from_class_id

# Load environment variables
load_dotenv()

# Initialize Flask app
app = Flask(__name__)

# Load configuration
env = os.getenv('FLASK_ENV', 'development')
app.config.from_object(config[env])

# Initialize extensions
CORS(app, origins=app.config['CORS_ORIGINS'])

# Load YOLO model
print(f"Loading YOLO model from: {app.config['MODEL_PATH']}")
model = YOLO(app.config['MODEL_PATH'], task='detect')
print(f"Model loaded with {len(model.names)} classes")


def preprocess_image(image_data):
    """Decode a base64 image and return a PIL Image in RGB."""
    try:
        # Handle data URL format (data:image/jpeg;base64,...)
        if ',' in image_data:
            image_data = image_data.split(',')[1]
        
        image_bytes = base64.b64decode(image_data)
        image = Image.open(io.BytesIO(image_bytes))
        
        if image.mode != 'RGB':
            image = image.convert('RGB')
        
        return image
    except Exception as e:
        raise ValueError(f"Invalid image data: {str(e)}")


def get_prediction(image):
    """Run inference using YOLOv8 and return the best prediction."""
    results = model(image, conf=app.config['DETECTION_CONFIDENCE_THRESHOLD'])
    result = results[0]
    
    if len(result.boxes) == 0:
        return None
    
    # Get the detection with highest confidence
    import numpy as np
    confidences = result.boxes.conf.cpu().numpy()
    class_ids = result.boxes.cls.cpu().numpy().astype(int)
    max_conf_idx = np.argmax(confidences)
    
    return {
        'class_id': int(class_ids[max_conf_idx]),
        'confidence': float(confidences[max_conf_idx])
    }


@app.route('/api/detect', methods=['POST'])
def detect_product():
    """
    Detect product from image.

    Expected JSON:
    {
        "image": "base64_encoded_image_data"
    }

    Returns:
    {
        "classId": ...,
        "productName": ...,
        "category": ...,
        "confidence": ...
    }
    """
    try:
        data = request.json
        image_data = data.get('image')
        
        if not image_data:
            return jsonify({'error': 'No image provided'}), 400

        # Process image and get prediction
        image = preprocess_image(image_data)
        prediction = get_prediction(image)
        
        if not prediction:
            return jsonify({'error': 'No objects detected in image'}), 400

        class_id = prediction['class_id']
        confidence = prediction['confidence']
        
        # Get product name and category
        product_name = model.names[class_id]
        category = get_category_from_class_id(class_id)

        print(f"Detected: {product_name} ({confidence:.2%})")

        return jsonify({
            "success": True,
            "classId": class_id,
            "productName": product_name,
            "category": category,
            "confidence": round(confidence * 100, 2)
        }), 200

    except Exception as e:
        print(f"Error in detection: {e}")
        return jsonify({
            "error": "Internal server error",
            "message": str(e)
        }), 500

@app.route('/api/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        "status": "healthy",
        "model": "loaded",
        "classes": len(model.names)
    }), 200




if __name__ == '__main__':
    app.run(
        debug=app.config['DEBUG'],
        host='0.0.0.0',
        port=5000
    )