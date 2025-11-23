import sys
import json
import os
import datetime
from paddleocr import PaddleOCR
from pdf2image import convert_from_path
import cv2
import numpy as np
from PIL import Image

def log(msg):
    now = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    print(f"[{now}] {msg}", file=sys.stderr, flush=True)

def preprocess_image(image_path):
    """Предобработка страницы перед OCR: баланс, шумоподавление, адаптивная бинаризация."""
    img = cv2.imread(image_path)
    gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)

    # Немного шумоподавления
    gray = cv2.fastNlMeansDenoising(gray, h=15)

    # Усиление контраста
    gray = cv2.equalizeHist(gray)

    # Адаптивная бинаризация — работает на сложных фонах
    thresh = cv2.adaptiveThreshold(
        gray, 255,
        cv2.ADAPTIVE_THRESH_GAUSSIAN_C,
        cv2.THRESH_BINARY,
        35, 15
    )

    cv2.imwrite(image_path, thresh)

def main():
    file_paths = sys.argv[1:]
    if not file_paths:
        print(json.dumps({"error": "Нет входных файлов"}), flush=True)
        sys.exit(1)

    log(f"Запуск OCR для файлов: {file_paths}")

    try:
        ocr = PaddleOCR(
            use_doc_orientation_classify=False,
            use_doc_unwarping=False,
            use_textline_orientation=False,
            lang='ru'
        )
        log("Модель PaddleOCR успешно инициализирована")
    except Exception as e:
        err = f"Ошибка инициализации модели: {str(e)}"
        log(err)
        print(json.dumps({"error": err}, ensure_ascii=False), flush=True)
        sys.exit(1)

    output_dir = os.path.join(os.path.dirname(__file__), "ocr_output")
    os.makedirs(output_dir, exist_ok=True)

    results_all = {}

    for file_path in file_paths:
        try:
            log(f"▶ Обработка файла: {file_path}")
            file_ext = os.path.splitext(file_path)[1].lower()

            page_texts = {}

            # ===== Если это PDF =====
            if file_ext == ".pdf":
                log("PDF обнаружен, выполняется конвертация в изображения...")
                try:
                    pages = convert_from_path(file_path, dpi=300)
                except Exception as e:
                    raise RuntimeError(f"Ошибка конвертации PDF: {e}")

                log(f"Конвертировано страниц: {len(pages)}")

                for idx, page in enumerate(pages, start=1):
                    tmp_img_path = os.path.join(output_dir, f"tmp_page_{idx}.jpg")
                    page.save(tmp_img_path, "JPEG")
                    preprocess_image(tmp_img_path)

                    log(f"OCR для страницы {idx}")
                    results = ocr.predict(input=tmp_img_path)
                    all_texts = []

                    for i, res in enumerate(results, start=1):
                        img_out = os.path.join(output_dir, f"{os.path.basename(file_path)}_page{idx}_result_{i}.jpg")
                        json_out = os.path.join(output_dir, f"{os.path.basename(file_path)}_page{idx}_result_{i}.json")
                        res.save_to_img(img_out)
                        res.save_to_json(json_out)

                        if os.path.exists(json_out):
                            with open(json_out, "r", encoding="utf-8") as jf:
                                data = json.load(jf)
                                if "rec_texts" in data:
                                    all_texts.extend(data["rec_texts"])

                    page_texts[idx] = "\n".join(all_texts).strip()

            # ===== Если это изображение =====
            else:
                results = ocr.predict(input=file_path)
                all_texts = []

                for i, res in enumerate(results, start=1):
                    img_out = os.path.join(output_dir, f"{os.path.basename(file_path)}_result_{i}.jpg")
                    json_out = os.path.join(output_dir, f"{os.path.basename(file_path)}_result_{i}.json")
                    res.save_to_img(img_out)
                    res.save_to_json(json_out)

                    if os.path.exists(json_out):
                        with open(json_out, "r", encoding="utf-8") as jf:
                            data = json.load(jf)
                            if "rec_texts" in data:
                                all_texts.extend(data["rec_texts"])

                page_texts[1] = "\n".join(all_texts).strip()

            results_all[os.path.basename(file_path)] = page_texts

        except Exception as e:
            err = f"Ошибка при обработке {file_path}: {str(e)}"
            log(err)
            print(json.dumps({"error": err}, ensure_ascii=False), flush=True)
            sys.exit(1)

    # Формируем выходные данные
    json_path = os.path.join(os.path.dirname(__file__), "ocr_output.json")
    with open(json_path, "w", encoding="utf-8") as jf:
        json.dump(results_all, jf, ensure_ascii=False, indent=2)

    log(f"JSON сохранён: {json_path}")

    # Для stdout
    print(json.dumps(results_all, ensure_ascii=False), flush=True)

if __name__ == "__main__":
    main()