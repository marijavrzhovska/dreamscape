from flask import Flask, request, jsonify
import requests

app = Flask(__name__)

OLLAMA_URL = "http://localhost:11434/api/generate"

@app.post("/chat")
def chat():
    user_prompt = request.json.get("prompt", "")
    
    payload = {
        "model": "moj-mistral",
        "prompt": user_prompt,
        "stream": False,
        "options": {
            "num_ctx": 8192,
            "temperature": 0.0,       
            "top_p": 0.0,             
            "seed": 42,                
            "num_predict": 500        
        }
    }
    
    try:
        response = requests.post(OLLAMA_URL, json=payload)
        response_data = response.json()
        
        answer = response_data.get("response", "")
        
        return jsonify({"response": answer.strip()})
    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == "__main__":
    app.run(port=5001)