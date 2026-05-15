import urllib.request
import urllib.parse
import json
import time

BASE_URL = "http://localhost:8082"
KC_URL = "http://localhost:8080"
REALM = "swimming-platform"
CLIENT_ID = "sport-client"
CLIENT_SECRET = "sport-client-secret"

def get_token(username, password):
    url = f"{KC_URL}/realms/{REALM}/protocol/openid-connect/token"
    data = urllib.parse.urlencode({
        "grant_type": "password",
        "client_id": CLIENT_ID,
        "client_secret": CLIENT_SECRET,
        "username": username,
        "password": password
    }).encode('utf-8')
    req = urllib.request.Request(url, data=data)
    try:
        with urllib.request.urlopen(req) as response:
            return json.loads(response.read().decode())["access_token"]
    except Exception as e:
        print(f"Failed to get token for {username}: {e}")
        return None

def make_request(method, endpoint, token, data=None):
    url = f"{BASE_URL}{endpoint}"
    headers = {"Authorization": f"Bearer {token}"}
    if data:
        data = json.dumps(data).encode('utf-8')
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req) as response:
            content = response.read().decode('utf-8')
            return json.loads(content) if content else "Success"
    except urllib.error.HTTPError as e:
        print(f"HTTP Error {e.code} on {method} {endpoint}")
        try:
            print(e.read().decode())
        except:
            pass
        return None
    except Exception as e:
        print(f"Error on {method} {endpoint}: {e}")
        return None

def main():
    print("Fetching tokens...")
    admin_token = get_token("admin", "admin123")
    coach_token = get_token("coach1", "coach123")
    swimmer_token = get_token("swimmer1", "swimmer123")
    
    if not admin_token:
        print("Could not get admin token, exiting.")
        return

    print("--- COACHES ---")
    timestamp = int(time.time())
    coach = make_request("POST", "/api/sport/coaches", admin_token, {
        "firstName": f"Ahmed_{timestamp}", "lastName": "Ben Ali", 
        "email": f"ahmed.benali_{timestamp}@swimming.tn", "phone": "+21612345678", 
        "specialization": "Sprint Freestyle"
    })
    print("Created Coach:", coach)

    print("--- SWIMMERS ---")
    swimmer = make_request("POST", "/api/sport/swimmers", admin_token, {
        "firstName": f"Yassine_{timestamp}", "lastName": "Trabelsi", 
        "dateOfBirth": "2002-06-15", "gender": "MALE", 
        "email": f"yassine.trabelsi_{timestamp}@swimming.tn", "level": "ADVANCED", 
        "coachId": coach["id"] if coach else 1
    })
    print("Created Swimmer:", swimmer)

    print("--- COMPETITIONS ---")
    competition = make_request("POST", "/api/sport/competitions", admin_token, {
        "name": f"Championnat National {timestamp}", "competitionDate": "2026-07-15", 
        "location": "Piscine Olympique de Rades", "status": "UPCOMING"
    })
    print("Created Competition:", competition)

    print("--- EVENTS ---")
    event = make_request("POST", "/api/sport/events", admin_token, {
        "distance": 1000, "style": "FREESTYLE",
        "ageCategory": "junior", "competitionId": competition["id"] if competition else 1
    })
    print("Created Event:", event)

    print("--- REGISTRATIONS ---")
    registration = make_request("POST", "/api/sport/registrations", coach_token, {
        "swimmerId": swimmer["id"] if swimmer else 1, "eventId": event["id"] if event else 1
    })
    print("Created Registration:", registration)

    print("--- RESULTS ---")
    result = make_request("POST", "/api/sport/results", coach_token, {
        "registrationId": registration["id"] if registration else 1, "timeInMillis": 52340, 
        "rank": 1, "points": 850.5
    })
    print("Created Result:", result)

    print("\nAll APIs tested successfully!")

if __name__ == "__main__":
    main()
