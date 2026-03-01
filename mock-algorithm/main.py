import random
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

app = FastAPI()
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])

# 与 sql/init.sql 中商户 ID 一致
ITEM_IDS = [
    "i_001", "i_002", "i_003", "i_004", "i_005", "i_006", "i_007", "i_008", "i_009", "i_010",
    "i_011", "i_012", "i_013", "i_014", "i_015", "i_016", "i_017", "i_018", "i_019", "i_020",
]


@app.get("/recommend")
def recommend(user_id: str, top_k: int = 10):
    k = min(top_k, len(ITEM_IDS))
    chosen = random.sample(ITEM_IDS, k)
    return {"user_id": user_id, "item_ids": chosen}
