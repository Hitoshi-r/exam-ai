from flask import Flask, request, jsonify
from paddleocr import PaddleOCR
from werkzeug.utils import secure_filename
import traceback
import os
import uuid

app = Flask(__name__)

ocr = PaddleOCR(lang="ch")

@app.route("/ocr", methods=["POST"])
def recognize():
    try:
        file = request.files.get("file")

        if file is None:
            return jsonify({"code": 400, "message": "没有上传文件"})

        os.makedirs("uploads", exist_ok=True)
        safe_name = secure_filename(file.filename or "")
        if not safe_name:
            safe_name = "upload"
        path = os.path.join("uploads", f"{uuid.uuid4().hex}_{safe_name}")
        file.save(path)

        result = ocr.predict(path)

        texts = []

        for item in result:
            if isinstance(item, dict):
                rec_texts = item.get("rec_texts", [])
                texts.extend(rec_texts)

        return jsonify({
            "code": 200,
            "text": "\n".join(texts)
        })

    except Exception as e:
        traceback.print_exc()
        return jsonify({
            "code": 500,
            "message": str(e)
        }), 500

if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5001)
