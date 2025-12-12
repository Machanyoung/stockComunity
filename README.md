# Stock Community 📈

코스피 상위 50개 종목의 실시간 시세를 확인하고 의견을 나누는 커뮤니티입니다.

## 🛠 실행 전 필수 설정 (Prerequisites)

이 프로젝트를 실행하려면 **MySQL**과 **Python**이 설치되어 있어야 합니다.

### 1. Python 라이브러리 설치
터미널에서 아래 명령어를 실행해 필수 라이브러리를 설치해주세요.
bash
pip install pykrx pandas


### 2. 데이터베이스 생성
MySQL 클라이언트에서 `src/main/resources/sql/create_stock_db.sql` 파일의 내용을 실행하여 DB와 기초 데이터를 세팅하세요.

### 3. 환경 설정 수정
`src/main/resources/application.properties` 파일을 열고 본인의 환경에 맞게 수정하세요.
- `spring.datasource.password`: 본인의 MySQL 비밀번호 입력
- `stock.python.executable`: 파이썬 실행 경로 입력 (예: python, python3, 또는 절대경로)

## 🚀 실행 방법
터미널에서 프로젝트 루트 경로로 이동 후 아래 명령어를 실행하세요.

bash
./gradlew bootRun