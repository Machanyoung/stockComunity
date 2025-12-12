import sys
import json
import warnings
from datetime import datetime, timedelta

# 불필요한 경고 메시지 차단
warnings.filterwarnings("ignore")

try:
    from pykrx import stock
except Exception as exc:
    print(json.dumps({"error": str(exc)}))
    sys.exit(0)

def fetch_history(code, days=30):
    # 오늘 날짜와 30일 전 날짜 계산
    end_date = datetime.now().strftime("%Y%m%d")
    start_date = (datetime.now() - timedelta(days=days)).strftime("%Y%m%d")

    # pykrx로 일별 시세 조회 (시가, 고가, 저가, 종가, 거래량)
    try:
        df = stock.get_market_ohlcv_by_date(start_date, end_date, code)
    except Exception as e:
        return []

    results = []
    # 날짜별로 순회하며 필요한 데이터(날짜, 종가) 추출
    for date, row in df.iterrows():
        results.append({
            "date": date.strftime("%Y-%m-%d"), # 자바 LocalDate 파싱용 포맷
            "close": int(row['종가'])
        })

    return results

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print(json.dumps([]))
    else:
        code = sys.argv[1]
        data = fetch_history(code)
        print(json.dumps(data))