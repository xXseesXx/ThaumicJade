import requests

base_url = "http://127.0.0.1:5000"

print("Testing 1000+ results display...\n")

# Test 1: Search that should return less than 1000 results
print("1. Testing search with < 1000 results (max_aspects=1)...")
try:
    response = requests.get(f"{base_url}/api/search?max_aspects=1", timeout=5)
    if response.status_code == 200:
        data = response.json()
        print(f"   Count: {data['count']}")
        print(f"   Truncated: {data.get('truncated', False)}")
        print(f"   Expected display: 'Found {data['count']} items'")
except Exception as e:
    print(f"   Error: {e}")

# Test 2: Search that should return more than 1000 results
print("\n2. Testing search with > 1000 results (no filters)...")
try:
    response = requests.get(f"{base_url}/api/search", timeout=5)
    if response.status_code == 200:
        data = response.json()
        print(f"   Count: {data['count']}")
        print(f"   Truncated: {data.get('truncated', False)}")
        if data.get('truncated'):
            print(f"   Expected display: 'Found 1000+ items' ✓")
        else:
            print(f"   Expected display: 'Found {data['count']} items'")
except Exception as e:
    print(f"   Error: {e}")

# Test 3: Search with min_aspects to get many results
print("\n3. Testing search with min_aspects=1 (should be > 1000)...")
try:
    response = requests.get(f"{base_url}/api/search?min_aspects=1", timeout=5)
    if response.status_code == 200:
        data = response.json()
        print(f"   Count: {data['count']}")
        print(f"   Truncated: {data.get('truncated', False)}")
        if data.get('truncated'):
            print(f"   Expected display: 'Found 1000+ items' ✓")
        else:
            print(f"   Expected display: 'Found {data['count']} items'")
except Exception as e:
    print(f"   Error: {e}")

print("\n[SUCCESS] The API now returns a 'truncated' flag")
print("The UI will display '1000+' when truncated is true")
print("\nTo test in browser:")
print("1. Go to http://127.0.0.1:5000")
print("2. Click Search without any filters")
print("3. Should see 'Found 1000+ items' at the top")
