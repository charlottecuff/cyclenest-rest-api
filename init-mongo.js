db = db.getSiblingDB('cyclenest');

db.items.insertMany([
  {
    _id: "i00001",
    itemID: 1,
    ownerID: 123,
    name: "Mountain Bike",
    category: "Bikes",
    postcode: "M1 1AA",
    location: "Manchester",
    latitude: 53.4808,
    longitude: -2.2426,
    dailyRate: 25,
    available: true,
    condition: "Good",
    description: "Perfect for trails and rough terrain"
  },
  {
    _id: "i00002",
    itemID: 2,
    ownerID: 576,
    name: "Road Bike",
    category: "Bikes",
    postcode: "S1 3AA",
    location: "Sheffield",
    latitude: 53.385,
    longitude: -1.468,
    dailyRate: 30,
    available: true,
    condition: "Excellent",
    description: "Fast road bike perfect for fitness"
  },
  {
    _id: "i00003",
    itemID: 3,
    ownerID: 789,
    name: "Bike Helmet",
    category: "Safety Gear",
    postcode: "LS1 1AA",
    location: "Leeds",
    latitude: 53.8008,
    longitude: -1.5491,
    dailyRate: 5,
    available: true,
    condition: "New",
    description: "Safety certified helmet"
  }
]);

print('✓ Sample data inserted successfully');