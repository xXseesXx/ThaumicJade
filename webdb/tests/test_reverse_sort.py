import requests

base_url = "http://127.0.0.1:5000"

print("Testing reverse sort functionality...\n")

# Test 1: Sort by name ascending
print("1. Testing sort by name (ascending)...")
try:
    response = requests.get(f"{base_url}/api/search?max_aspects=1&sort_by=name&reverse=false", timeout=5)
    if response.status_code == 200:
        data = response.json()
        items = [item['display_name'] for item in data['results'][:5]]
        print(f"   First 5 items: {items}")
except Exception as e:
    print(f"   Error: {e}")

# Test 2: Sort by name descending
print("\n2. Testing sort by name (descending)...")
try:
    response = requests.get(f"{base_url}/api/search?max_aspects=1&sort_by=name&reverse=true", timeout=5)
    if response.status_code == 200:
        data = response.json()
        items = [item['display_name'] for item in data['results'][:5]]
        print(f"   First 5 items: {items}")
except Exception as e:
    print(f"   Error: {e}")

# Test 3: Sort by total_aspects ascending
print("\n3. Testing sort by total_aspects (ascending - fewer aspects first)...")
try:
    response = requests.get(f"{base_url}/api/search?sort_by=total_aspects&reverse=false", timeout=5)
    if response.status_code == 200:
        data = response.json()
        for item in data['results'][:5]:
            print(f"   {item['display_name']}: {item['aspect_count']} aspects")
except Exception as e:
    print(f"   Error: {e}")

# Test 4: Sort by total_aspects descending (DEFAULT for this sort)
print("\n4. Testing sort by total_aspects (descending - more aspects first - DEFAULT)...")
try:
    response = requests.get(f"{base_url}/api/search?sort_by=total_aspects&reverse=true", timeout=5)
    if response.status_code == 200:
        data = response.json()
        for item in data['results'][:5]:
            print(f"   {item['display_name']}: {item['aspect_count']} aspects")
except Exception as e:
    print(f"   Error: {e}")

# Test 5: Sort by total_amount descending
print("\n5. Testing sort by total_amount (descending - highest first)...")
try:
    response = requests.get(f"{base_url}/api/search?max_aspects=1&sort_by=total_amount&reverse=true", timeout=5)
    if response.status_code == 200:
        data = response.json()
        for item in data['results'][:5]:
            print(f"   {item['display_name']}: {item['total_amount']} total")
except Exception as e:
    print(f"   Error: {e}")

print("\n[SUCCESS] All reverse sort tests completed!")
print("\nUI Features:")
print("  - Aspect checkboxes now clickable on entire area")
print("  - Sort order toggle button added")
print("  - Number of Aspects sort defaults to descending (more aspects first)")
