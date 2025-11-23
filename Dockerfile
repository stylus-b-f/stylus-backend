# ===========================
# 1. Сборка JAR через Maven
# ===========================
FROM maven:3.9.4-eclipse-temurin-21 AS builder
WORKDIR /app

# Кэшируем зависимости Maven (экономия времени при пересборке)
COPY pom.xml .
RUN mvn dependency:go-offline

# Копируем весь исходный код и собираем JAR
COPY . .
RUN mvn clean package -DskipTests


# ===========================
# 2. Основной Runtime слой (Java + Python + OCR)
# ===========================
FROM eclipse-temurin:21-jdk

# --- Установка системных зависимостей для PaddleOCR и PDF ---
RUN apt-get update && apt-get install -y \
    python3 python3-pip \
    libglib2.0-0 libsm6 libxrender1 libxext6 libgl1 \
    swig build-essential wget git \
    poppler-utils \
 && ln -sf /usr/bin/python3 /usr/bin/python \
 && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# ===========================
# 3. Установка Python-зависимостей
# ===========================
COPY requirements.txt .
RUN pip install --no-cache-dir --break-system-packages -r requirements.txt

# ===========================
# 4. Предзагрузка моделей PaddleOCR
# ===========================
# Этот шаг прогревает OCR — модели скачиваются один раз при сборке
RUN python3 -c "from paddleocr import PaddleOCR; PaddleOCR(lang='ru')"


# ===========================
# 5. Копируем Java-приложение и Python-скрипты
# ===========================
COPY --from=builder /app/target/*.jar /app/app.jar
COPY --from=builder /app/src/main/java/org/educational/stylus/app/scripts /app/scripts

# OCR-путь в ENV (чтобы Java знала, где искать Python-скрипт)
ENV OCR_SCRIPT_PATH=/app/scripts/ocr_parser_combined.py

# ===========================
# 6. Папки и права
# ===========================
RUN mkdir -p /app/uploads /root/.paddlex/official_models && \
    chmod -R 777 /app/uploads /root/.paddlex

# ===========================
# 7. Запуск
# ===========================
EXPOSE 6666
ENTRYPOINT ["java", "-jar", "/app/app.jar"]