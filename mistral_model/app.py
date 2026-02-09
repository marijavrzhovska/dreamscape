from flask import Flask, request, jsonify
from llama_cpp import Llama

app = Flask(__name__)

llm = Llama(
    model_path="C:/Users/marij/models/mistral-7b-instruct-v0.2.Q5_K_S.gguf",
    n_ctx=4096,
    n_batch=256)

@app.post("/chat")
def chat():
    prompt = request.json["prompt"]
    response = llm.create_completion(
        prompt=prompt,
        max_tokens=150
    )
    return jsonify({"response": response["choices"][0]["text"]})

if __name__ == "__main__":
    app.run(port=5001)
    