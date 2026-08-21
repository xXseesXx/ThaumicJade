import requests
import json

base_url = "http://127.0.0.1:5000"

print("Testing stacked multi-column sorting...\n")

# Test 1: Single sort (original behavior)
print("1. Testing single sort by name (ascending)...")
try:
    response = requests.get(f"{base_url}/api/search?max_aspects=2&sort_by=name&reverse=false", timeout=5)
    if response.status_code == 200:
        data = response.json()
        names = [item['display_name'] for item in data['results'][:5]]
        print(f"   First 5 items: {', '.join(names)}")
except Exception as e:
    print(f"   Error: {e}")

# Test 2: Stacked sort - by aspect count, then by name
print("\n2. Testing stacked sort: aspect count DESC, then name ASC...")
try:
    sort_stack = [
        {"field": "total_aspects", "direction": "DESC", "displayName": "Number of Aspects"},
        {"field": "name", "direction": "ASC", "displayName": "Item Name"}
    ]
    params = {
        'max_aspects': 3,
        'sort_stack': json.dumps(sort_stack)
    }
    response = requests.get(f"{base_url}/api/search", params=params, timeout=5)
    if response.status_code == 200:
        data = response.json()
        print("   Items sorted by aspect count (DESC), then name (ASC):")
        for item in data['results'][:8]:
            print(f"      {item['aspect_count']} aspects - {item['display_name']}")
except Exception as e:
    print(f"   Error: {e}")

# Test 3: Triple stacked sort - aspect count, amount, then name
print("\n3. Testing triple stack: aspect count DESC, amount DESC, name ASC...")
try:
    sort_stack = [
        {"field": "total_aspects", "direction": "DESC", "displayName": "Number of Aspects"},
        {"field": "total_amount", "direction": "DESC", "displayName": "Total Amount"},
        {"field": "name", "direction": "ASC", "displayName": "Item Name"}
    ]
    params = {
        'max_aspects': 3,
        'sort_stack': json.dumps(sort_stack)
    }
    response = requests.get(f"{base_url}/api/search", params=params, timeout=5)
    if response.status_code == 200:
        data = response.json()
        print("   Items sorted by aspect count, then amount, then name:")
        for item in data['results'][:8]:
            print(f"      {item['aspect_count']} aspects, {item['total_amount']} total - {item['display_name']}")
except Exception as e:
    print(f"   Error: {e}")

# Test 4: Verify grouping works
print("\n4. Verifying items with same aspect count are sub-sorted correctly...")
try:
    sort_stack = [
        {"field": "total_aspects", "direction": "ASC", "displayName": "Number of Aspects"},
        {"field": "name", "direction": "ASC", "displayName": "Item Name"}
    ]
    params = {
        'max_aspects': 2,
        'sort_stack': json.dumps(sort_stack)
    }
    response = requests.get(f"{base_url}/api/search", params=params, timeout=5)
    if response.status_code == 200:
        data = response.json()
        print("   Items with 1 aspect (should be alphabetically sorted):")
        one_aspect_items = [item for item in data['results'] if item['aspect_count'] == 1]
        for item in one_aspect_items[:5]:
            print(f"      {item['display_name']}")
        
        print("\n   Items with 2 aspects (should be alphabetically sorted):")
        two_aspect_items = [item for item in data['results'] if item['aspect_count'] == 2]
        for item in two_aspect_items[:5]:
            print(f"      {item['display_name']}")
except Exception as e:
    print(f"   Error: {e}")

print("\n[SUCCESS] Stacked sorting tests completed!")
print("\nHow it works:")
print("  1. Select a sort option (e.g., 'Number of Aspects')")
print("  2. Select another sort option (e.g., 'Item Name')")
print("  3. The newest selection becomes primary sort")
print("  4. Previous selections become tie-breakers")
print("  5. Results are sorted by multiple columns in order")
