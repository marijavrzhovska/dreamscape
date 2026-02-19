import os
from dotenv import load_dotenv
from flask import Flask, request, jsonify
from flask_cors import CORS
from groq import Groq

load_dotenv()

app = Flask(__name__)
CORS(app)

client = Groq(
    api_key=os.environ.get("GROQ_API_KEY"),
)

@app.post("/chat")
def chat():
    user_data = request.json.get("prompt", "")
    #od backend
    print(user_data[:500] + "...") 

    if not user_data:
        return jsonify({"error": "No prompt provided"}), 400

    try:
        chat_completion = client.chat.completions.create(
            model="llama-3.1-8b-instant",
            messages=[
                {
                    "role": "system", 
                    "content": (
                        "You are a strict Travel Database Assistant. "
                        "1. ONLY answer for the city the user specifically asked for. "
                        "2. If there are no hotels/flights for that specific city, simply say: "
                        "'I'm sorry, I don't have any data for [City Name] in my database.' "
                        "3. DO NOT suggest hotels in other cities unless the user asks for 'any city'. "
                        "4. Format the output as a clean list with: **Hotel Name** - **Price**."
                    )
                },
                {
                    "role": "user", 
                    "content": user_data 
                }
            ],
            temperature=0.0,
            max_tokens=1024,
        )
        
        bot_response = chat_completion.choices[0].message.content
        return jsonify({"response": bot_response.strip()})

    except Exception as e:
        print(f"Error: {e}")
        return jsonify({"error": str(e)}), 500

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5001)