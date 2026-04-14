import firebase_admin
from firebase_admin import credentials
from firebase_admin import db
from faker import Faker
import random
import time
import sys

# Initialize Faker with Indian locale
fake = Faker('en_IN')

# Setup Firebase Admin SDK
# Make sure you have downloaded serviceAccountKey.json from Firebase console
try:
    cred = credentials.Certificate('serviceAccountKey.json')
    firebase_admin.initialize_app(cred, {
        'databaseURL': 'https://blood-bank2-59d73-default-rtdb.firebaseio.com'
    })
except Exception as e:
    print(f"Error initializing Firebase Admin: {e}")
    print("\nEnsure that you have downloaded 'serviceAccountKey.json' from your Firebase Console:")
    print("1. Go to Project Settings -> Service Accounts")
    print("2. Click 'Generate new private key'")
    print("3. Save it as 'serviceAccountKey.json' in this directory.")
    sys.exit(1)

blood_types = ["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"]

print("Starting fake data generation...")
ref = db.reference('bloodbank_users')

# We'll generate 250 records
NUM_RECORDS = 250

for i in range(NUM_RECORDS):
    uid = fake.uuid4()
    name = fake.name()
    email = fake.email()
    phone = fake.phone_number()
    blood = random.choice(blood_types)
    age = random.randint(18, 60)
    address = fake.address().replace('\n', ', ')
    timesDonated = random.randint(0, 5)
    lastDonationDate = fake.date_between(start_date='-1y', end_date='today').strftime("%Y-%m-%d") if timesDonated > 0 else ""
    
    user_data = {
        "uid": uid,
        "name": name,
        "email": email,
        "phone": phone,
        "bloodType": blood,
        "age": age,
        "address": address,
        "role": "user",
        "profileImageUrl": "",
        "timesDonated": timesDonated,
        "lastDonationDate": lastDonationDate,
        "availableToDonate": True,
        "createdAt": int(time.time() * 1000)
    }
    
    # Save to realtime database using UID as key
    ref.child(uid).set(user_data)
    
    if (i + 1) % 50 == 0:
        print(f"Generated {i + 1} users...")

print(f"Successfully generated {NUM_RECORDS} mock users!")
