db = db.getSiblingDB('customer_db');

db.createCollection('customer');

db.customer.insertMany([
  {
    _id: ObjectId("650000000000000000000001"),
    firstName: "John",
    lastName: "Doe",
    email: "john.doe@example.com",
    address: {
      street: "Main Street",
      houseNumber: "10A",
      zipCode: "10001",
      city: "New York",
      country: "USA"
    }
  },
  {
    _id: ObjectId("650000000000000000000002"),
    firstName: "Jane",
    lastName: "Smith",
    email: "jane.smith@example.com",
    address: {
      street: "Broadway",
      houseNumber: "250",
      zipCode: "10002",
      city: "New York",
      country: "USA"
    }
  },
  {
    _id: ObjectId("650000000000000000000003"),
    firstName: "Oleksandr",
    lastName: "Shevchenko",
    email: "oleksandr.shevchenko@example.com",
    address: {
      street: "Khreshchatyk St",
      houseNumber: "15",
      zipCode: "01001",
      city: "Kyiv",
      country: "Ukraine"
    }
  }
]);
