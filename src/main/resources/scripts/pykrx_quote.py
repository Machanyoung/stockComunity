import datetime
import json
import sys
from typing import Any, Dict

try:
    from pykrx import stock  # type: ignore
except Exception as exc:  # pragma: no cover - runtime dependency
    print(json.dumps({
        "success": False,
        "error": f"pykrx import error: {exc}"
    }, ensure_ascii=False))
    sys.exit(0)


def nearest_trading_day() -> datetime.date:
    today = datetime.date.today()
    nearest = stock.get_nearest_business_day_in_a_week(today.strftime("%Y%m%d"))
    return datetime.datetime.strptime(nearest, "%Y%m%d").date()


def fetch_quote(code: str) -> Dict[str, Any]:
    base_date = nearest_trading_day()
    date_str = base_date.strftime("%Y%m%d")

    ohlcv = stock.get_market_ohlcv_by_date(date_str, date_str, code)
    if ohlcv.empty:
        return {"success": False, "error": "No OHLCV data returned"}

    row = ohlcv.iloc[0]
    market_cap = None
    try:
        market_cap_df = stock.get_market_cap(date_str)
        if code in market_cap_df.index:
            market_cap = int(market_cap_df.loc[code]["시가총액"])
    except Exception:
        # 시가총액 조회 실패는 치명적이지 않으므로 무시
        market_cap = None

    quote = {
        "date": base_date.isoformat(),
        "open": float(row["시가"]),
        "high": float(row["고가"]),
        "low": float(row["저가"]),
        "close": float(row["종가"]),
        "volume": int(row["거래량"]),
        "marketCap": market_cap,
    }
    return {"success": True, "quote": quote}


def main() -> None:
    if len(sys.argv) < 2:
        print(json.dumps({"success": False, "error": "Stock code is required"}))
        return

    code = sys.argv[1].strip()
    try:
        result = fetch_quote(code)
    except Exception as exc:  # pragma: no cover - runtime dependency
        result = {"success": False, "error": str(exc)}

    print(json.dumps(result, ensure_ascii=False))


if __name__ == "__main__":
    main()
