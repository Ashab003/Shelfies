# Python AI service: loads the YOLOv8 model and answers /api/detect
FROM python:3.12-slim

# System libraries OpenCV (used by ultralytics) needs
RUN apt-get update && apt-get install -y \
    libgl1 \
    libglib2.0-0 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Install the CPU-only build of torch first. The normal Linux torch from PyPI includes
# CUDA (GPU) libraries and makes the image several GB bigger, which we don't need here.
RUN pip install --no-cache-dir torch==2.5.1 torchvision==0.20.1 \
    --index-url https://download.pytorch.org/whl/cpu

# The rest of the requirements (torch is already satisfied from the step above)
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# App code + the model in models/best.pt
COPY . .

EXPOSE 5000

ENV FLASK_ENV=production

CMD ["python", "app.py"]
