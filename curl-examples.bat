@echo off
setlocal enabledelayedexpansion

REM ═══════════════════════════════════════════════════════════════
REM  Swimming Platform — cURL Examples
REM  Base URL: http://localhost:8090 (via API Gateway)
REM  Direct:   http://localhost:8082 (sport-service)
REM ═══════════════════════════════════════════════════════════════

set BASE_URL=http://localhost:8082
set KC_URL=http://localhost:8080
set REALM=swimming-platform
set CLIENT_ID=sport-client
set CLIENT_SECRET=sport-client-secret

REM ─────────────────────────────────────────────────
REM 1. GET ACCESS TOKEN (Admin)
REM ─────────────────────────────────────────────────
echo === Getting Admin Token ===
for /f "delims=" %%i in ('curl -s -X POST "%KC_URL%/realms/%REALM%/protocol/openid-connect/token" ^
  -H "Content-Type: application/x-www-form-urlencoded" ^
  -d "grant_type=password" ^
  -d "client_id=%CLIENT_ID%" ^
  -d "client_secret=%CLIENT_SECRET%" ^
  -d "username=admin" ^
  -d "password=admin123" ^
  ^| python -c "import sys,json; print(json.load(sys.stdin)['access_token'])"') do set ADMIN_TOKEN=%%i

echo Admin token: !ADMIN_TOKEN:~0,50!...

REM ─────────────────────────────────────────────────
REM 2. GET ACCESS TOKEN (Coach)
REM ─────────────────────────────────────────────────
echo.
echo === Getting Coach Token ===
for /f "delims=" %%i in ('curl -s -X POST "%KC_URL%/realms/%REALM%/protocol/openid-connect/token" ^
  -H "Content-Type: application/x-www-form-urlencoded" ^
  -d "grant_type=password" ^
  -d "client_id=%CLIENT_ID%" ^
  -d "client_secret=%CLIENT_SECRET%" ^
  -d "username=coach1" ^
  -d "password=coach123" ^
  ^| python -c "import sys,json; print(json.load(sys.stdin)['access_token'])"') do set COACH_TOKEN=%%i

echo Coach token: !COACH_TOKEN:~0,50!...

REM ─────────────────────────────────────────────────
REM 3. GET ACCESS TOKEN (Swimmer)
REM ─────────────────────────────────────────────────
echo.
echo === Getting Swimmer Token ===
for /f "delims=" %%i in ('curl -s -X POST "%KC_URL%/realms/%REALM%/protocol/openid-connect/token" ^
  -H "Content-Type: application/x-www-form-urlencoded" ^
  -d "grant_type=password" ^
  -d "client_id=%CLIENT_ID%" ^
  -d "client_secret=%CLIENT_SECRET%" ^
  -d "username=swimmer1" ^
  -d "password=swimmer123" ^
  ^| python -c "import sys,json; print(json.load(sys.stdin)['access_token'])"') do set SWIMMER_TOKEN=%%i

echo Swimmer token: !SWIMMER_TOKEN:~0,50!...

REM ═══════════════════════════════════════════════════════════════
REM  COACH CRUD
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   COACH OPERATIONS
echo =========================================

REM Create Coach
echo.
echo --- POST /api/sport/coaches (Admin) ---
curl -s -X POST "%BASE_URL%/api/sport/coaches" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"firstName\": \"Ahmed\", \"lastName\": \"Ben Ali\", \"email\": \"ahmed.benali@swimming.tn\", \"phone\": \"+21612345678\", \"specialization\": \"Sprint Freestyle\"}" ^
  | python -m json.tool

REM List Coaches
echo.
echo --- GET /api/sport/coaches (Admin) ---
curl -s -X GET "%BASE_URL%/api/sport/coaches" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  | python -m json.tool

REM Update Coach
echo.
echo --- PUT /api/sport/coaches/1 (Admin) ---
curl -s -X PUT "%BASE_URL%/api/sport/coaches/1" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"firstName\": \"Ahmed\", \"lastName\": \"Ben Ali\", \"email\": \"ahmed.benali@swimming.tn\", \"phone\": \"+21612345678\", \"specialization\": \"Sprint & Distance\"}" ^
  | python -m json.tool

REM ═══════════════════════════════════════════════════════════════
REM  SWIMMER CRUD
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   SWIMMER OPERATIONS
echo =========================================

REM Create Swimmer (assigned to coach)
echo.
echo --- POST /api/sport/swimmers (Admin) ---
curl -s -X POST "%BASE_URL%/api/sport/swimmers" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"firstName\": \"Yassine\", \"lastName\": \"Trabelsi\", \"dateOfBirth\": \"2002-06-15\", \"gender\": \"MALE\", \"email\": \"yassine.trabelsi@swimming.tn\", \"phone\": \"+21698765432\", \"level\": \"ADVANCED\", \"coachId\": 1}" ^
  | python -m json.tool

REM Create another swimmer
echo.
echo --- POST /api/sport/swimmers (Coach) ---
curl -s -X POST "%BASE_URL%/api/sport/swimmers" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"firstName\": \"Sara\", \"lastName\": \"Mansouri\", \"dateOfBirth\": \"2004-03-22\", \"gender\": \"FEMALE\", \"email\": \"sara.mansouri@swimming.tn\", \"level\": \"INTERMEDIATE\", \"coachId\": 1}" ^
  | python -m json.tool

REM List all swimmers
echo.
echo --- GET /api/sport/swimmers (Admin) ---
curl -s -X GET "%BASE_URL%/api/sport/swimmers" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  | python -m json.tool

REM Get swimmers by coach
echo.
echo --- GET /api/sport/swimmers/coach/1 (Coach) ---
curl -s -X GET "%BASE_URL%/api/sport/swimmers/coach/1" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  | python -m json.tool

REM Swimmer cannot list all (should get 403)
echo.
echo --- GET /api/sport/swimmers (Swimmer — expect 403) ---
curl -s -o nul -w "HTTP Status: %%{http_code}" ^
  -X GET "%BASE_URL%/api/sport/swimmers" ^
  -H "Authorization: Bearer %SWIMMER_TOKEN%"
echo.

REM ═══════════════════════════════════════════════════════════════
REM  TRAINING SESSION CRUD
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   TRAINING SESSION OPERATIONS
echo =========================================

REM Create Training Session
echo.
echo --- POST /api/sport/training-sessions (Coach) ---
curl -s -X POST "%BASE_URL%/api/sport/training-sessions" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"sessionDate\": \"2026-06-01\", \"startTime\": \"08:00\", \"durationMinutes\": 90, \"location\": \"Olympic Pool - Rades\", \"objective\": \"Endurance training - 3000m sets\", \"coachId\": 1, \"swimmerIds\": [1, 2]}" ^
  | python -m json.tool

REM List Training Sessions
echo.
echo --- GET /api/sport/training-sessions (Coach) ---
curl -s -X GET "%BASE_URL%/api/sport/training-sessions" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  | python -m json.tool

REM ═══════════════════════════════════════════════════════════════
REM  COMPETITION CRUD
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   COMPETITION OPERATIONS
echo =========================================

REM Create Competition (Admin only)
echo.
echo --- POST /api/sport/competitions (Admin) ---
curl -s -X POST "%BASE_URL%/api/sport/competitions" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"name\": \"Championnat National de Natation 2026\", \"competitionDate\": \"2026-07-15\", \"location\": \"Piscine Olympique de Rades\", \"status\": \"UPCOMING\", \"description\": \"National swimming championship - all categories\"}" ^
  | python -m json.tool

REM Swimmer CAN view competitions
echo.
echo --- GET /api/sport/competitions (Swimmer) ---
curl -s -X GET "%BASE_URL%/api/sport/competitions" ^
  -H "Authorization: Bearer %SWIMMER_TOKEN%" ^
  | python -m json.tool

REM Filter by status
echo.
echo --- GET /api/sport/competitions?status=UPCOMING (Swimmer) ---
curl -s -X GET "%BASE_URL%/api/sport/competitions?status=UPCOMING" ^
  -H "Authorization: Bearer %SWIMMER_TOKEN%" ^
  | python -m json.tool

REM ═══════════════════════════════════════════════════════════════
REM  EVENT CRUD
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   EVENT OPERATIONS
echo =========================================

REM Create Event
echo.
echo --- POST /api/sport/events (Admin) ---
curl -s -X POST "%BASE_URL%/api/sport/events" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"distance\": 100, \"style\": \"FREESTYLE\", \"ageCategory\": \"Senior\", \"competitionId\": 1}" ^
  | python -m json.tool

REM Create another event
echo.
echo --- POST /api/sport/events - 200m Butterfly (Admin) ---
curl -s -X POST "%BASE_URL%/api/sport/events" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"distance\": 200, \"style\": \"BUTTERFLY\", \"ageCategory\": \"Junior\", \"competitionId\": 1}" ^
  | python -m json.tool

REM List events for competition
echo.
echo --- GET /api/sport/events/competition/1 ---
curl -s -X GET "%BASE_URL%/api/sport/events/competition/1" ^
  -H "Authorization: Bearer %SWIMMER_TOKEN%" ^
  | python -m json.tool

REM ═══════════════════════════════════════════════════════════════
REM  REGISTRATION
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   REGISTRATION OPERATIONS
echo =========================================

REM Register swimmer to event
echo.
echo --- POST /api/sport/registrations (Coach) ---
curl -s -X POST "%BASE_URL%/api/sport/registrations" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"swimmerId\": 1, \"eventId\": 1}" ^
  | python -m json.tool

REM Register second swimmer
echo.
echo --- POST /api/sport/registrations - swimmer 2 (Coach) ---
curl -s -X POST "%BASE_URL%/api/sport/registrations" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"swimmerId\": 2, \"eventId\": 1}" ^
  | python -m json.tool

REM List registrations by event
echo.
echo --- GET /api/sport/registrations/event/1 ---
curl -s -X GET "%BASE_URL%/api/sport/registrations/event/1" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  | python -m json.tool

REM ═══════════════════════════════════════════════════════════════
REM  RESULTS
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   RESULT OPERATIONS
echo =========================================

REM Record result for swimmer 1 (time: 52.34s = 52340ms)
echo.
echo --- POST /api/sport/results (Coach) ---
curl -s -X POST "%BASE_URL%/api/sport/results" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"registrationId\": 1, \"timeInMillis\": 52340, \"rank\": 1, \"points\": 850.5}" ^
  | python -m json.tool

REM Record result for swimmer 2 (time: 54.12s = 54120ms)
echo.
echo --- POST /api/sport/results - swimmer 2 (Coach) ---
curl -s -X POST "%BASE_URL%/api/sport/results" ^
  -H "Authorization: Bearer %COACH_TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"registrationId\": 2, \"timeInMillis\": 54120, \"rank\": 2, \"points\": 780.0}" ^
  | python -m json.tool

REM View results by event (ranked)
echo.
echo --- GET /api/sport/results/event/1 (Swimmer) ---
curl -s -X GET "%BASE_URL%/api/sport/results/event/1" ^
  -H "Authorization: Bearer %SWIMMER_TOKEN%" ^
  | python -m json.tool

REM View results by swimmer
echo.
echo --- GET /api/sport/results/swimmer/1 ---
curl -s -X GET "%BASE_URL%/api/sport/results/swimmer/1" ^
  -H "Authorization: Bearer %SWIMMER_TOKEN%" ^
  | python -m json.tool

REM ═══════════════════════════════════════════════════════════════
REM  DELETE (Admin only)
REM ═══════════════════════════════════════════════════════════════

echo.
echo =========================================
echo   DELETE OPERATIONS (Admin)
echo =========================================

REM Delete result
echo.
echo --- DELETE /api/sport/results/1 (Admin) ---
curl -s -o nul -w "HTTP Status: %%{http_code}" ^
  -X DELETE "%BASE_URL%/api/sport/results/1" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.

REM Delete swimmer (Admin only — Coach should get 403)
echo.
echo --- DELETE /api/sport/swimmers/2 (Coach — expect 403) ---
curl -s -o nul -w "HTTP Status: %%{http_code}" ^
  -X DELETE "%BASE_URL%/api/sport/swimmers/2" ^
  -H "Authorization: Bearer %COACH_TOKEN%"
echo.

echo.
echo --- DELETE /api/sport/swimmers/2 (Admin) ---
curl -s -o nul -w "HTTP Status: %%{http_code}" ^
  -X DELETE "%BASE_URL%/api/sport/swimmers/2" ^
  -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.

echo.
echo === All cURL examples completed! ===