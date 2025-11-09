# ===========================
# 🧱 1. Сборка JAR через Maven
# ===========================
FROM maven:3.9.4-eclipse-temurin-21 AS builder
WORKDIR /app

# Кэшируем зависимости Maven (это экономит 1–2 минуты)
COPY pom.xml .
RUN mvn dependency:go-offline

# Теперь копируем остальной код и билдим
COPY . .
RUN mvn clean package -DskipTests


# ===========================
# 🐍 2. Основной Runtime слой
# ===========================
FROM eclipse-temurin:21-jdk

# Устанавливаем системные зависимости для Python + OCR
RUN apt-get update && apt-get install -y \
    python3 python3-pip \
    libglib2.0-0 libsm6 libxrender1 libxext6 libgl1 \
    swig build-essential wget git && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app

# ===========================
# ⚙️ 3. Python-зависимости (кэшируются отдельно)
# ===========================
# Создаём requirements.txt отдельно, чтобы не пересобирать заново при каждом изменении кода
COPY requirements.txt .
RUN pip install --break-system-packages -r requirements.txt

# ===========================
# 📦 4. Копируем Java-приложение и модели
# ===========================
COPY --from=builder /app/target/*.jar app.jar
COPY src/main/java/org/educational/stylus/app/scripts /app/scripts

# Модель PaddleOCR (чтобы не качалась заново)
COPY eslav_PP-OCRv5_mobile_rec /root/.paddlex/official_models/eslav_PP-OCRv5_mobile_rec

# Папка для загрузок
RUN mkdir -p /app/uploads && chmod -R 777 /app/uploads

EXPOSE 6666
ENTRYPOINT ["java", "-jar", "app.jar"]