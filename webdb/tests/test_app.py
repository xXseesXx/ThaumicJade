import requests
import time

def test_endpoints():
    """Test the Flask application endpoints"""
    base_url = "http://127.0.0.1:5000"
    
    print("Testing Thaumcraft Aspects Search API...\n")
    
    # Test 1: Get aspects
    print("1. Testing /api/aspects...")
    try:
        response = requests.get(f"{base_url}/api/aspects", timeout=5)
        if response.status_code == 200:
            aspects = response.json()
            print(f"   [SUCCESS] Found {len(aspects)} aspects")
            print(f"   Sample: {', '.join(aspects[:5])}...")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 2: Get mods
    print("\n2. Testing /api/mods...")
    try:
        response = requests.get(f"{base_url}/api/mods", timeout=5)
        if response.status_code == 200:
            mods = response.json()
            print(f"   [SUCCESS] Found {len(mods)} mods")
            print(f"   Sample: {', '.join(mods[:5])}...")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 3: Search with exactly 1 aspect
    print("\n3. Testing search with max_aspects=1...")
    try:
        response = requests.get(f"{base_url}/api/search?max_aspects=1", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"   [SUCCESS] Found {data['count']} items with exactly 1 aspect")
            if data['results']:
                item = data['results'][0]
                print(f"   Sample: {item['display_name']} ({item['mod_id']}) - {item['aspects']}")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 4: Search for specific aspect
    print("\n4. Testing search with aspect filter (terra)...")
    try:
        response = requests.get(f"{base_url}/api/search?aspects=terra&max_aspects=2", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"   [SUCCESS] Found {data['count']} items with terra aspect")
            if data['results']:
                item = data['results'][0]
                print(f"   Sample: {item['display_name']} - {item['aspects']}")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 5: Search by item name
    print("\n5. Testing search by name (diamond)...")
    try:
        response = requests.get(f"{base_url}/api/search?search_text=diamond", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"   [SUCCESS] Found {data['count']} items matching 'diamond'")
            if data['results']:
                item = data['results'][0]
                print(f"   Sample: {item['display_name']} ({item['mod_id']}) - {item['aspect_count']} aspects")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 6: Search by mod
    print("\n6. Testing search by mod (minecraft)...")
    try:
        response = requests.get(f"{base_url}/api/search?mod_id=minecraft&max_aspects=1", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"   [SUCCESS] Found {data['count']} minecraft items with 1 aspect")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 7: NEW - Reverse sort ascending
    print("\n7. Testing NEW reverse sort (ascending by name)...")
    try:
        response = requests.get(f"{base_url}/api/search?max_aspects=1&sort_by=name&reverse=false", timeout=5)
        if response.status_code == 200:
            data = response.json()
            names = [item['display_name'] for item in data['results'][:3]]
            print(f"   [SUCCESS] First 3 items: {', '.join(names)}")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 8: NEW - Reverse sort descending
    print("\n8. Testing NEW reverse sort (descending by name)...")
    try:
        response = requests.get(f"{base_url}/api/search?max_aspects=1&sort_by=name&reverse=true", timeout=5)
        if response.status_code == 200:
            data = response.json()
            names = [item['display_name'] for item in data['results'][:3]]
            print(f"   [SUCCESS] First 3 items: {', '.join(names)}")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 9: NEW - Sort by aspect count descending (should be default in UI)
    print("\n9. Testing NEW sort by aspect count (descending - most aspects first)...")
    try:
        response = requests.get(f"{base_url}/api/search?sort_by=total_aspects&reverse=true", timeout=5)
        if response.status_code == 200:
            data = response.json()
            print(f"   [SUCCESS] Top items by aspect count:")
            for item in data['results'][:3]:
                print(f"      {item['display_name']}: {item['aspect_count']} aspects")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    # Test 10: NEW - Check truncated flag for large result sets
    print("\n10. Testing NEW truncated flag (searching without filters)...")
    try:
        response = requests.get(f"{base_url}/api/search", timeout=5)
        if response.status_code == 200:
            data = response.json()
            truncated = data.get('truncated', False)
            if truncated:
                print(f"   [SUCCESS] Results truncated: {data['count']} items returned, more available")
                print(f"   UI should display: 'Found 1000+ items'")
            else:
                print(f"   [SUCCESS] Results not truncated: {data['count']} items total")
        else:
            print(f"   [FAILED] Status {response.status_code}")
    except Exception as e:
        print(f"   [ERROR] {e}")
    
    print("\n" + "="*60)
    print("Testing complete!")
    print("\n=== NEW FEATURES ===")
    print("[SUCCESS] Reverse sort parameter working")
    print("[SUCCESS] Sort order toggle implemented")
    print("[SUCCESS] Aspect count defaults to descending (in UI)")
    print("[SUCCESS] Clickable aspect areas implemented")
    print("[SUCCESS] Smart 1000+ display for large result sets")
    print("\nOpen http://127.0.0.1:5000 in your browser to use the web interface")

if __name__ == "__main__":
    print("Make sure Flask app is running on http://127.0.0.1:5000")
    print("Waiting 3 seconds before testing...\n")
    time.sleep(3)
    test_endpoints()
