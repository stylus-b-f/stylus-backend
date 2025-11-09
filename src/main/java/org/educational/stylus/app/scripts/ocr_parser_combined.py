import sys
import json
import os
import datetime
from paddleocr import PaddleOCR

def log(msg):
    now = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    print(f"[{now}] {msg}", file=sys.stderr, flush=True)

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

    all_texts = []
    output_dir = os.path.join(os.path.dirname(__file__), "ocr_output")
    os.makedirs(output_dir, exist_ok=True)

    for file_path in file_paths:
        try:
            log(f"▶ Обработка файла: {file_path}")
            results = ocr.predict(input=file_path)

            for i, res in enumerate(results, start=1):
                img_out = os.path.join(output_dir, f"result_{i}.jpg")
                json_out = os.path.join(output_dir, f"result_{i}.json")
                res.save_to_img(img_out)
                res.save_to_json(json_out)
                log(f"Сохранены: {img_out}, {json_out}")

                # Извлекаем текст из JSON-файла (rec_texts)
                if os.path.exists(json_out):
                    with open(json_out, "r", encoding="utf-8") as jf:
                        data = json.load(jf)
                        if "rec_texts" in data:
                            all_texts.extend(data["rec_texts"])

        except Exception as e:
            err = f"Ошибка при обработке {file_path}: {str(e)}"
            log(err)
            print(json.dumps({"error": err}, ensure_ascii=False), flush=True)
            sys.exit(1)

    formatted_text = " ".join(all_texts).strip()

    json_path = os.path.join(os.path.dirname(__file__), "ocr_output.json")
    txt_path = os.path.join(os.path.dirname(__file__), "ocr_output.txt")

    with open(json_path, "w", encoding="utf-8") as jf:
        json.dump({"rec_texts": all_texts, "formatted_text": formatted_text},
                  jf, ensure_ascii=False, indent=2)
    with open(txt_path, "w", encoding="utf-8") as tf:
        tf.write(formatted_text)

    log(f"JSON сохранён: {json_path}")
    log(f"TXT сохранён: {txt_path}")

    # Это уйдёт в stdout -> твой backend его получит
    print(json.dumps({
        "rec_texts": all_texts,
        "formatted_text": formatted_text
    }, ensure_ascii=False), flush=True)

if __name__ == "__main__":
    main()
