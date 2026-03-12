# 🌍 Tour Planner — Java Console Application

A Java-based console application for booking and managing travel trips, built with JDBC and MySQL. Supports user registration, default and customized trip booking, payment processing, and receipt generation.

---

## 📌 Features

- **User Registration** — Register with name, phone, and auto-generated email
- **Default Trip Booking** — Choose from available trip packages
- **Customized Trip Booking** — Enter your own source, destination, dates, and people
- **Payment System** — Supports Cash / Card / UPI with amount auto-calculation
- **Receipt Generation** — Generates `.txt` receipt and uploads it to the database as a BLOB
- **Admin Panel** — Manage users, trips, travel modes, payments, and receipts
- **Linked List** — In-memory user list using a custom singly linked list
- **Data Structures** — Uses `HashMap`, `HashSet`, `ArrayList`, and custom `LinkedList`

---

## 🗂️ Project Structure

```
tourplanner/
│
├── Main.java              # Entry point — main menu
├── Reg.java               # User registration + Admin login
├── Booking.java           # Booking logic (default & customized)
├── Destination.java       # Trip customization flow
├── Payment.java           # Payment processing
├── available_trip.java    # View available trips + CustomizedTrip class
├── TravelMode.java        # TravelMode model class
├── TravelModeS.java       # Travel mode DB operations (add/update/view)
└── User.java              # User model class
```

---

## 🛢️ Database Schema (MySQL)

Database name: `tour_planner`

**Tables used:**
- `User` — stores user details (uid, uname, uphone, uemail)
- `available_trip` — stores trip packages (trip_id, source, destination, travel_mode, departure_date, return_date, price, seats_available)
- `booking` — stores all bookings (booking_id, destination_id, people, status, travel_date, travel_mode_id, user_id, trip_id)
- `customized_trip` — stores user-customized trip details
- `payment` — stores payment records with receipt BLOB (payment_id, booking_id, amount, payment_mode, payment_date, receipt_blob, receipt_filename)
- `destinations` — list of destinations (d_id, dname)
- `travel_modes` — list of travel modes (mode_id, mode_name, description)

**Stored Procedures used:**
- `insert_available_trip(...)` — insert a new trip
- `update_seats_available(trip_id, new_seats)` — update seat count

---

## ⚙️ Setup & How to Run

### Prerequisites
- Java JDK 8 or above
- MySQL Server running locally
- MySQL JDBC Driver (`mysql-connector-java.jar`)

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/shreyshah28/tourplanner.git
cd tourplanner
```

**2. Set up the database**
- Open MySQL and create the database:
```sql
CREATE DATABASE tour_planner;
```
- Import your schema and data (if you have a `.sql` file, run it here)

**3. Add JDBC driver to classpath**

Download `mysql-connector-java.jar` and place it in the project folder.

**4. Compile all Java files**
```bash
javac -cp .;mysql-connector-java.jar *.java
```

**5. Run the application**
```bash
java -cp .;mysql-connector-java.jar main
```

> On Mac/Linux, replace `;` with `:` in the classpath

---

## 👤 Admin Credentials

| Field    | Value      |
|----------|------------|
| Admin ID | `admin`    |
| Password | `admin001` |

---

## 🧱 Concepts Used

| Concept | Where Used |
|---|---|
| JDBC | All DB operations (Booking, Payment, Reg, TravelModeS) |
| Inheritance | `Booking` extends `BaseBooking` |
| Encapsulation | All model classes (User, TravelMode) |
| Custom Linked List | In-memory user tracking in `Reg.java` |
| HashMap | Booking map, travel mode map |
| HashSet | Validating trip IDs and destination IDs |
| Stored Procedures | `CallableStatement` in addNewTrip, updateSeats |
| File I/O | Receipt generation as `.txt` file |
| BLOB | Receipt uploaded/downloaded from DB |
| Transactions | `commit()` / `rollback()` in booking and registration |
| Input Validation | Phone, date, name, people count |

---

## 📸 Screenshots

> *(Add screenshots of the console output here)*

---

## 🙋 Author

**Shrey Shah**  
GitHub: [@shreyshah28](https://github.com/shreyshah28)  
Branch: CSE-AI | Semester 4

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
